package com.exteraplugins.max_cactus_export;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.RecyclerListView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Main {

    private static final String TAG = "MaxCactusExport";
    private static final int MP = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WC = ViewGroup.LayoutParams.WRAP_CONTENT;

    public static void load() {
        Log.d(TAG, "MaxCactusExport DEX loaded");
    }

    public static class ItemInfo {
        public final String id;
        public final String name;
        public final String subtext;

        public ItemInfo(String id, String name, String subtext) {
            this.id = id;
            this.name = name;
            this.subtext = subtext;
        }
    }

    // ------------------------------------------------------------------
    // Material Design 3 (M3 / Material You) Semantic Color Tokens
    // Supports Android 12+ Dynamic Color with tonal M3 fallback
    // ------------------------------------------------------------------

    public static class M3Palette {
        public final boolean dark;
        public final int surface;
        public final int surfaceContainerLow;
        public final int surfaceContainer;
        public final int surfaceContainerHigh;
        public final int surfaceContainerHighest;

        public final int primary;
        public final int onPrimary;
        public final int primaryContainer;
        public final int onPrimaryContainer;

        public final int secondaryContainer;
        public final int onSecondaryContainer;

        public final int onSurface;
        public final int onSurfaceVariant;
        public final int outline;
        public final int outlineVariant;

        private static int getSysColor(Context ctx, String name, int fallback) {
            if (ctx != null && Build.VERSION.SDK_INT >= 31) {
                try {
                    int id = ctx.getResources().getIdentifier(name, "color", "android");
                    if (id != 0) {
                        return ctx.getColor(id);
                    }
                } catch (Throwable ignored) {}
            }
            return fallback;
        }

        private static int blend(int color1, int color2, float ratio) {
            float inv = 1.0f - ratio;
            int r = (int) (Color.red(color1) * inv + Color.red(color2) * ratio);
            int g = (int) (Color.green(color1) * inv + Color.green(color2) * ratio);
            int b = (int) (Color.blue(color1) * inv + Color.blue(color2) * ratio);
            return Color.rgb(
                    Math.min(255, Math.max(0, r)),
                    Math.min(255, Math.max(0, g)),
                    Math.min(255, Math.max(0, b))
            );
        }

        public static M3Palette resolve(Context ctx) {
            boolean isDark = Theme.isCurrentThemeDark();
            return new M3Palette(ctx, isDark);
        }

        private M3Palette(Context ctx, boolean isDark) {
            this.dark = isDark;
            if (isDark) {
                int n900 = getSysColor(ctx, "system_neutral1_900", 0xFF191C20);
                int n800 = getSysColor(ctx, "system_neutral1_800", 0xFF2E3135);
                int n1000 = getSysColor(ctx, "system_neutral1_1000", 0xFF0C0E12);
                int n100 = getSysColor(ctx, "system_neutral1_100", 0xFFE2E2E9);
                int nv200 = getSysColor(ctx, "system_neutral2_200", 0xFFC4C6D0);
                int nv400 = getSysColor(ctx, "system_neutral2_400", 0xFF8E9099);
                int nv700 = getSysColor(ctx, "system_neutral2_700", 0xFF44474F);

                this.surface = blend(n900, n1000, 0.55f);
                this.surfaceContainerLow = blend(n900, n1000, 0.25f);
                this.surfaceContainer = n900;
                this.surfaceContainerHigh = blend(n900, n800, 0.45f);
                this.surfaceContainerHighest = blend(n900, n800, 0.85f);

                this.primary = getSysColor(ctx, "system_accent1_200", 0xFFB0C6FF);
                this.onPrimary = getSysColor(ctx, "system_accent1_800", 0xFF002D6E);
                this.primaryContainer = getSysColor(ctx, "system_accent1_700", 0xFF28437F);
                this.onPrimaryContainer = getSysColor(ctx, "system_accent1_100", 0xFFD9E2FF);

                this.secondaryContainer = getSysColor(ctx, "system_accent2_700", 0xFF3E4759);
                this.onSecondaryContainer = getSysColor(ctx, "system_accent2_100", 0xFFDAE2F9);

                this.onSurface = n100;
                this.onSurfaceVariant = nv200;
                this.outline = nv400;
                this.outlineVariant = nv700;
            } else {
                int n10 = getSysColor(ctx, "system_neutral1_10", 0xFFFBFBFF);
                int n50 = getSysColor(ctx, "system_neutral1_50", 0xFFF0F1F8);
                int n100 = getSysColor(ctx, "system_neutral1_100", 0xFFE3E5EE);
                int n900 = getSysColor(ctx, "system_neutral1_900", 0xFF1A1B20);
                int nv700 = getSysColor(ctx, "system_neutral2_700", 0xFF45464F);
                int nv500 = getSysColor(ctx, "system_neutral2_500", 0xFF757780);
                int nv200 = getSysColor(ctx, "system_neutral2_200", 0xFFC5C6D0);

                this.surface = blend(n10, n50, 0.25f);
                this.surfaceContainerLow = blend(n10, n50, 0.55f);
                this.surfaceContainer = n50;
                this.surfaceContainerHigh = blend(n50, n100, 0.50f);
                this.surfaceContainerHighest = n100;

                this.primary = getSysColor(ctx, "system_accent1_600", 0xFF3E5AA9);
                this.onPrimary = 0xFFFFFFFF;
                this.primaryContainer = getSysColor(ctx, "system_accent1_100", 0xFFD9E2FF);
                this.onPrimaryContainer = getSysColor(ctx, "system_accent1_900", 0xFF001945);

                this.secondaryContainer = getSysColor(ctx, "system_accent2_100", 0xFFDAE2F9);
                this.onSecondaryContainer = getSysColor(ctx, "system_accent2_900", 0xFF131C2B);

                this.onSurface = n900;
                this.onSurfaceVariant = nv700;
                this.outline = nv500;
                this.outlineVariant = nv200;
            }
        }
    }

    public static Drawable createM3Ripple(int bgColor, int rippleColor, float topRadiusDp, float bottomRadiusDp, int strokeColor) {
        float tR = AndroidUtilities.dp(topRadiusDp);
        float bR = AndroidUtilities.dp(bottomRadiusDp);
        float[] radii = new float[] { tR, tR, tR, tR, bR, bR, bR, bR };

        GradientDrawable content = new GradientDrawable();
        content.setColor(bgColor);
        content.setCornerRadii(radii);
        if (strokeColor != 0) {
            content.setStroke(AndroidUtilities.dp(1), strokeColor);
        }

        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadii(radii);

        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    public static GradientDrawable createM3Shape(int bgColor, float topRadiusDp, float bottomRadiusDp, int strokeColor) {
        float tR = AndroidUtilities.dp(topRadiusDp);
        float bR = AndroidUtilities.dp(bottomRadiusDp);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        gd.setCornerRadii(new float[] { tR, tR, tR, tR, bR, bR, bR, bR });
        if (strokeColor != 0) {
            gd.setStroke(AndroidUtilities.dp(1), strokeColor);
        }
        return gd;
    }

    public static void pyShowSheet(
            BaseFragment fragment,
            boolean isExport,
            String itemsJson,
            String stringsJson,
            Utilities.Callback<String> callback
    ) {
        if (fragment == null || fragment.getParentActivity() == null) return;
        try {
            List<ItemInfo> items = new ArrayList<ItemInfo>();
            if (itemsJson != null && itemsJson.length() > 0) {
                JSONArray arr = new JSONArray(itemsJson);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    items.add(new ItemInfo(
                            obj.getString("id"),
                            obj.optString("name", obj.getString("id")),
                            obj.optString("subtext", "")
                    ));
                }
            }

            JSONObject stringsObj = null;
            if (stringsJson != null && stringsJson.length() > 0) {
                stringsObj = new JSONObject(stringsJson);
            }

            ImportExportSheet sheet = new ImportExportSheet(
                    fragment, isExport, items, stringsObj, callback
            );
            sheet.show();
        } catch (Throwable t) {
            Log.e(TAG, "Error in pyShowSheet", t);
        }
    }

    // ─── Material Design 3 Bottom Sheet ────────────────────────────────────────

    public static class ImportExportSheet extends BottomSheet {

        private final BaseFragment fragment;
        private final boolean isExport;
        private final List<ItemInfo> items;
        private final JSONObject strings;
        private final Set<String> selected = new HashSet<String>();
        private final Utilities.Callback<String> callback;
        private M3Palette pal;

        private TextView actionBtn;
        private TextView selectAllBtn;
        private Adapter adapter;
        private boolean includeSettings = false;
        private boolean includeData = false;

        public ImportExportSheet(
                BaseFragment fragment,
                boolean isExport,
                List<ItemInfo> items,
                JSONObject strings,
                Utilities.Callback<String> callback
        ) {
            super(fragment.getParentActivity(), false, fragment.getResourceProvider());
            this.fragment = fragment;
            this.isExport = isExport;
            this.items = items != null ? items : new ArrayList<ItemInfo>();
            this.strings = strings != null ? strings : new JSONObject();
            this.callback = callback;

            for (ItemInfo item : this.items) {
                selected.add(item.id);
            }

            buildUI(fragment.getParentActivity());
        }

        @Override
        public boolean canDismissWithSwipe() {
            return false;
        }

        private String s(String key) {
            if (strings != null && strings.has(key)) {
                return strings.optString(key, key);
            }
            return key;
        }

        private static LinearLayout.LayoutParams lp(int w, int h) {
            return new LinearLayout.LayoutParams(w, h);
        }

        private void buildUI(Context ctx) {
            pal = M3Palette.resolve(ctx);

            setApplyTopPadding(false);
            setApplyBottomPadding(false);
            setCanDismissWithSwipe(false);
            setCanDismissWithTouchOutside(true);

            try {
                if (shadowDrawable != null) {
                    shadowDrawable.setColorFilter(new PorterDuffColorFilter(pal.surface, PorterDuff.Mode.MULTIPLY));
                }
            } catch (Throwable ignored) {}
            try {
                fixNavigationBar(pal.surface);
            } catch (Throwable ignored) {}

            LinearLayout root = new LinearLayout(ctx);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackground(createM3Shape(pal.surface, 28, 0, 0));
            root.setElevation(0f);

            // 1. M3 Drag Handle (32dp x 4dp pill)
            View handle = new View(ctx);
            int handleColor = (pal.onSurfaceVariant & 0x00FFFFFF) | 0x66000000;
            handle.setBackground(createM3Shape(handleColor, 999, 999, 0));
            LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(AndroidUtilities.dp(32), AndroidUtilities.dp(4));
            handleLp.gravity = Gravity.CENTER_HORIZONTAL;
            handleLp.topMargin = AndroidUtilities.dp(12);
            handleLp.bottomMargin = AndroidUtilities.dp(10);
            root.addView(handle, handleLp);

            // 2. Header (Title + Tonal Pill Select All)
            LinearLayout header = new LinearLayout(ctx);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(2), AndroidUtilities.dp(16), AndroidUtilities.dp(6));

            TextView title = new TextView(ctx);
            title.setText(isExport ? s("export_alert_title") : s("import_alert_title"));
            title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            title.setTextColor(pal.onSurface);
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, WC, 1f);
            titleLp.rightMargin = AndroidUtilities.dp(10);
            header.addView(title, titleLp);

            selectAllBtn = new TextView(ctx);
            selectAllBtn.setAllCaps(false);
            selectAllBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
            selectAllBtn.setTypeface(Typeface.DEFAULT_BOLD);
            selectAllBtn.setTextColor(pal.onSecondaryContainer);
            selectAllBtn.setGravity(Gravity.CENTER);
            selectAllBtn.setBackground(createM3Ripple(
                    pal.secondaryContainer,
                    (pal.onSecondaryContainer & 0x00FFFFFF) | 0x22000000,
                    999, 999, 0
            ));
            selectAllBtn.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(7), AndroidUtilities.dp(14), AndroidUtilities.dp(7));
            selectAllBtn.setClickable(true);
            selectAllBtn.setFocusable(true);
            selectAllBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    if (selected.size() == items.size()) {
                        selected.clear();
                    } else {
                        for (ItemInfo it : items) {
                            selected.add(it.id);
                        }
                    }
                    if (adapter != null) {
                        adapter.notifyDataSetChanged();
                    }
                    updateActionButton();
                    updateSelectAllBtn();
                }
            });
            header.addView(selectAllBtn, lp(WC, WC));
            root.addView(header, lp(MP, WC));

            // 3. Info subtitle
            TextView infoTv = new TextView(ctx);
            infoTv.setText(isExport ? s("export_info") : s("import_info"));
            infoTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            infoTv.setTextColor(pal.onSurfaceVariant);
            infoTv.setLineSpacing(AndroidUtilities.dp(2), 1.0f);
            infoTv.setPadding(AndroidUtilities.dp(20), 0, AndroidUtilities.dp(20), AndroidUtilities.dp(12));
            root.addView(infoTv, lp(MP, WC));

            // 4. Segmented M3 Plugin List (RecyclerListView)
            RecyclerListView listView = new RecyclerListView(ctx, fragment.getResourceProvider());
            listView.setLayoutManager(new LinearLayoutManager(ctx));
            listView.setVerticalScrollBarEnabled(false);
            listView.setClipToPadding(false);
            listView.setPadding(0, AndroidUtilities.dp(2), 0, AndroidUtilities.dp(2));
            adapter = new Adapter(ctx);
            listView.setAdapter(adapter);

            listView.setOnItemClickListener(new RecyclerListView.OnItemClickListener() {
                @Override
                public void onItemClick(View view, int position) {
                    if (position < 0 || position >= items.size()) return;
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    ItemInfo item = items.get(position);
                    if (selected.contains(item.id)) {
                        selected.remove(item.id);
                    } else {
                        selected.add(item.id);
                    }
                    if (adapter != null) {
                        adapter.notifyItemChanged(position);
                    }
                    updateActionButton();
                    updateSelectAllBtn();
                }
            });

            int listH = Math.min(AndroidUtilities.dp(59) * Math.max(items.size(), 1),
                    (int) (AndroidUtilities.displaySize.y * 0.38f));
            root.addView(listView, lp(MP, Math.max(listH, AndroidUtilities.dp(72))));

            // 5. Segmented M3 Options Cards (Settings + Plugin Data, with M3 Switches)
            LinearLayout optionsWrap = new LinearLayout(ctx);
            optionsWrap.setOrientation(LinearLayout.VERTICAL);
            optionsWrap.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(12), AndroidUtilities.dp(16), AndroidUtilities.dp(4));

            String settingsSub = isExport ? s("export_settings_sub") : s("import_settings_sub");
            final M3OptionRow settingsRow = createOptionRow(ctx, s("include_settings"), settingsSub, includeSettings, 20f, 6f);
            settingsRow.container.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    includeSettings = !includeSettings;
                    updateM3SwitchView(settingsRow.switchTrack, settingsRow.switchThumb, includeSettings);
                    if (includeSettings) {
                        showWarningNotice(isExport ? s("export_warning") : s("import_warning"));
                    }
                }
            });
            LinearLayout.LayoutParams optTopLp = lp(MP, WC);
            optTopLp.bottomMargin = AndroidUtilities.dp(3);
            optionsWrap.addView(settingsRow.container, optTopLp);

            String dataSub = isExport ? s("include_plugin_data_sub") : s("import_data_sub");
            final M3OptionRow dataRow = createOptionRow(ctx, s("include_plugin_data"), dataSub, includeData, 6f, 20f);
            dataRow.container.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    includeData = !includeData;
                    updateM3SwitchView(dataRow.switchTrack, dataRow.switchThumb, includeData);
                    if (includeData) {
                        showWarningNotice(isExport ? s("export_warning") : s("import_warning"));
                    }
                }
            });
            optionsWrap.addView(dataRow.container, lp(MP, WC));

            root.addView(optionsWrap, lp(MP, WC));

            // 6. Bottom Action Bar with Edge-to-Edge Nav Inset Padding + M3 Filled Pill CTA
            int navBottom = 0;
            try {
                navBottom = AndroidUtilities.navigationBarHeight;
            } catch (Throwable ignored) {}

            LinearLayout bottomBar = new LinearLayout(ctx);
            bottomBar.setOrientation(LinearLayout.VERTICAL);
            bottomBar.setPadding(
                    AndroidUtilities.dp(16),
                    AndroidUtilities.dp(12),
                    AndroidUtilities.dp(16),
                    AndroidUtilities.dp(16) + navBottom
            );

            actionBtn = new TextView(ctx);
            actionBtn.setAllCaps(false);
            actionBtn.setGravity(Gravity.CENTER);
            actionBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            actionBtn.setTypeface(Typeface.DEFAULT_BOLD);
            actionBtn.setTextColor(pal.onPrimary);
            actionBtn.setBackground(createM3Ripple(
                    pal.primary,
                    (pal.onPrimary & 0x00FFFFFF) | 0x33000000,
                    999, 999, 0
            ));
            actionBtn.setElevation(0f);
            actionBtn.setClickable(true);
            actionBtn.setFocusable(true);
            actionBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (selected.isEmpty()) return;
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    try {
                        JSONObject res = new JSONObject();
                        JSONArray selArr = new JSONArray();
                        for (ItemInfo it : items) {
                            if (selected.contains(it.id)) {
                                selArr.put(it.id);
                            }
                        }
                        res.put("selected", selArr);
                        res.put("includeSettings", includeSettings);
                        res.put("includeData", includeData);

                        dismiss();
                        if (callback != null) {
                            callback.run(res.toString());
                        }
                    } catch (Throwable t) {
                        Log.e(TAG, "Error in actionBtn onClick", t);
                    }
                }
            });
            bottomBar.addView(actionBtn, lp(MP, AndroidUtilities.dp(50)));

            root.addView(bottomBar, lp(MP, WC));

            setCustomView(root);
            updateActionButton();
            updateSelectAllBtn();
        }

        private static class M3OptionRow {
            final LinearLayout container;
            final FrameLayout switchTrack;
            final View switchThumb;

            M3OptionRow(LinearLayout container, FrameLayout switchTrack, View switchThumb) {
                this.container = container;
                this.switchTrack = switchTrack;
                this.switchThumb = switchThumb;
            }
        }

        private M3OptionRow createOptionRow(Context ctx, String titleText, String subText, boolean checked, float topR, float botR) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(AndroidUtilities.dp(56));
            int rowRipple = (pal.onSurface & 0x00FFFFFF) | 0x1A000000;
            row.setBackground(createM3Ripple(pal.surfaceContainer, rowRipple, topR, botR, 0));
            row.setElevation(0f);
            row.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(10), AndroidUtilities.dp(14), AndroidUtilities.dp(10));
            row.setClickable(true);
            row.setFocusable(true);

            LinearLayout textCol = new LinearLayout(ctx);
            textCol.setOrientation(LinearLayout.VERTICAL);

            TextView titleTv = new TextView(ctx);
            titleTv.setText(titleText);
            titleTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            titleTv.setTypeface(Typeface.DEFAULT_BOLD);
            titleTv.setTextColor(pal.onSurface);
            titleTv.setSingleLine(true);
            titleTv.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(titleTv, lp(MP, WC));

            if (subText != null && subText.length() > 0) {
                TextView subTv = new TextView(ctx);
                subTv.setText(subText);
                subTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
                subTv.setTextColor(pal.onSurfaceVariant);
                subTv.setMaxLines(2);
                subTv.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams subLp = lp(MP, WC);
                subLp.topMargin = AndroidUtilities.dp(2);
                textCol.addView(subTv, subLp);
            }

            LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, WC, 1f);
            textLp.rightMargin = AndroidUtilities.dp(12);
            row.addView(textCol, textLp);

            FrameLayout track = new FrameLayout(ctx);
            LinearLayout.LayoutParams trackLp = new LinearLayout.LayoutParams(AndroidUtilities.dp(48), AndroidUtilities.dp(28));
            track.setLayoutParams(trackLp);

            View thumb = new View(ctx);
            track.addView(thumb);
            updateM3SwitchView(track, thumb, checked);
            row.addView(track);

            return new M3OptionRow(row, track, thumb);
        }

        private void updateM3SwitchView(FrameLayout track, View thumb, boolean checked) {
            int trackBg = checked ? pal.primary : pal.surfaceContainerHighest;
            int trackStroke = checked ? 0 : pal.outline;
            track.setBackground(createM3Shape(trackBg, 999, 999, trackStroke));

            int thumbSize = AndroidUtilities.dp(checked ? 20 : 14);
            FrameLayout.LayoutParams thumbLp = new FrameLayout.LayoutParams(thumbSize, thumbSize);
            thumbLp.gravity = Gravity.CENTER_VERTICAL | (checked ? Gravity.RIGHT : Gravity.LEFT);
            if (checked) {
                thumbLp.rightMargin = AndroidUtilities.dp(4);
            } else {
                thumbLp.leftMargin = AndroidUtilities.dp(7);
            }
            thumb.setLayoutParams(thumbLp);
            thumb.setBackground(createM3Shape(checked ? pal.onPrimary : pal.outline, 999, 999, 0));
        }

        private void showWarningNotice(final String message) {
            if (message == null || message.length() == 0) return;
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (container != null) {
                            BulletinFactory.of(container, fragment != null ? fragment.getResourceProvider() : null)
                                    .createSimpleBulletin(message, "")
                                    .show();
                        } else if (fragment != null) {
                            BulletinFactory.of(fragment).createSimpleBulletin(message, "").show();
                        }
                    } catch (Throwable t) {
                        Log.e(TAG, "Error showing bulletin notice", t);
                    }
                }
            });
        }

        private void updateActionButton() {
            if (actionBtn != null) {
                String base = isExport ? s("export2") : s("import");
                actionBtn.setText(base + " (" + selected.size() + ")");
                actionBtn.setEnabled(!selected.isEmpty());
                actionBtn.setAlpha(selected.isEmpty() ? 0.42f : 1.0f);
            }
        }

        private void updateSelectAllBtn() {
            if (selectAllBtn != null) {
                if (selected.size() == items.size()) {
                    selectAllBtn.setText(s("deselect_all"));
                } else {
                    selectAllBtn.setText(s("select_all"));
                }
            }
        }

        // ─── Segmented M3 List Adapter ────────────────────────────────────────

        private class Adapter extends RecyclerView.Adapter<Adapter.VH> {
            private final Context ctx;

            Adapter(Context ctx) {
                this.ctx = ctx;
            }

            @Override
            public VH onCreateViewHolder(ViewGroup parent, int viewType) {
                LinearLayout row = new LinearLayout(ctx) {
                    @Override
                    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                        int w = View.MeasureSpec.getSize(widthMeasureSpec);
                        if (w > 0) {
                            widthMeasureSpec = View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY);
                        }
                        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
                    }
                };
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setMinimumHeight(AndroidUtilities.dp(56));
                row.setElevation(0f);
                row.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(10), AndroidUtilities.dp(14), AndroidUtilities.dp(10));

                RecyclerView.LayoutParams rlp = new RecyclerView.LayoutParams(MP, WC);
                rlp.leftMargin = AndroidUtilities.dp(16);
                rlp.rightMargin = AndroidUtilities.dp(16);
                row.setLayoutParams(rlp);

                TextView nameTv = new TextView(ctx);
                nameTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                nameTv.setTypeface(Typeface.DEFAULT_BOLD);
                nameTv.setTextColor(pal.onSurface);
                nameTv.setSingleLine(true);
                nameTv.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(0, WC, 1f);
                nameLp.rightMargin = AndroidUtilities.dp(10);
                row.addView(nameTv, nameLp);

                TextView badgeTv = new TextView(ctx);
                badgeTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
                badgeTv.setTypeface(Typeface.DEFAULT_BOLD);
                badgeTv.setTextColor(pal.onSecondaryContainer);
                badgeTv.setBackground(createM3Shape(pal.secondaryContainer, 999, 999, 0));
                badgeTv.setPadding(AndroidUtilities.dp(9), AndroidUtilities.dp(3), AndroidUtilities.dp(9), AndroidUtilities.dp(3));
                badgeTv.setSingleLine(true);
                LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(WC, WC);
                badgeLp.rightMargin = AndroidUtilities.dp(12);
                row.addView(badgeTv, badgeLp);

                TextView checkBox = new TextView(ctx);
                checkBox.setGravity(Gravity.CENTER);
                checkBox.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
                checkBox.setTypeface(Typeface.DEFAULT_BOLD);
                LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(AndroidUtilities.dp(22), AndroidUtilities.dp(22));
                row.addView(checkBox, cbLp);

                return new VH(row, nameTv, badgeTv, checkBox);
            }

            @Override
            public void onBindViewHolder(VH holder, int pos) {
                ItemInfo item = items.get(pos);
                int count = items.size();
                boolean checked = selected.contains(item.id);

                float topR = (pos == 0) ? 20f : 6f;
                float botR = (pos == count - 1) ? 20f : 6f;

                int rowBg = checked ? pal.surfaceContainerHigh : pal.surfaceContainer;
                int rowRipple = (pal.onSurface & 0x00FFFFFF) | 0x1A000000;
                holder.row.setBackground(createM3Ripple(rowBg, rowRipple, topR, botR, 0));

                RecyclerView.LayoutParams rlp = (RecyclerView.LayoutParams) holder.row.getLayoutParams();
                if (rlp != null) {
                    rlp.leftMargin = AndroidUtilities.dp(16);
                    rlp.rightMargin = AndroidUtilities.dp(16);
                    rlp.bottomMargin = (pos == count - 1) ? 0 : AndroidUtilities.dp(3);
                    holder.row.setLayoutParams(rlp);
                }

                holder.nameTv.setText(item.name);
                holder.nameTv.setTextColor(pal.onSurface);

                if (item.subtext != null && item.subtext.length() > 0) {
                    holder.badgeTv.setVisibility(View.VISIBLE);
                    holder.badgeTv.setText(item.subtext);
                    holder.badgeTv.setTextColor(checked ? pal.onPrimaryContainer : pal.onSecondaryContainer);
                    holder.badgeTv.setBackground(createM3Shape(
                            checked ? pal.primaryContainer : pal.secondaryContainer,
                            999, 999, 0
                    ));
                } else {
                    holder.badgeTv.setVisibility(View.GONE);
                }

                if (checked) {
                    holder.checkBox.setText("\u2713");
                    holder.checkBox.setTextColor(pal.onPrimary);
                    holder.checkBox.setBackground(createM3Shape(pal.primary, 7, 7, 0));
                } else {
                    holder.checkBox.setText("");
                    holder.checkBox.setBackground(createM3Shape(0x00000000, 7, 7, pal.outline));
                }
            }

            @Override
            public int getItemCount() {
                return items.size();
            }

            class VH extends RecyclerView.ViewHolder {
                final LinearLayout row;
                final TextView nameTv;
                final TextView badgeTv;
                final TextView checkBox;

                VH(LinearLayout row, TextView nameTv, TextView badgeTv, TextView checkBox) {
                    super(row);
                    this.row = row;
                    this.nameTv = nameTv;
                    this.badgeTv = badgeTv;
                    this.checkBox = checkBox;
                }
            }
        }
    }
}
