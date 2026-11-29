/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.extension.zalo;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.Locale;

/** Only the menu entry and its information dialog; no feature hooks or permissions. */
public final class Tp75Settings {
    private static final String ENTRY_TAG = "tp75-settings-entry";
    private static final String TITLE = "TP75 Settings";

    private Tp75Settings() { }

    public static void attach(View root, View anchor) {
        if (root == null || anchor == null || !(anchor.getParent() instanceof ViewGroup)) return;
        if (root.findViewWithTag(ENTRY_TAG) != null) return;
        ViewGroup parent = (ViewGroup) anchor.getParent();
        Context context = anchor.getContext();
        try {
            // Use the same native row class as Privacy: Zalo owns typography,
            // background, spacing, touch feedback and the trailing chevron.
            int iconId = context.getResources().getIdentifier(
                "zds_ic_setting_line_24", "drawable", context.getPackageName());
            if (iconId == 0) return;
            Class<?> rowClass = anchor.getClass();
            View row = (View) rowClass.getConstructor(Context.class).newInstance(context);
            rowClass.getMethod("setTitle", CharSequence.class).invoke(row, TITLE);
            rowClass.getMethod("setShowChevronRight", boolean.class).invoke(row, true);

            ImageView icon = new ImageView(context);
            icon.setLayoutParams(new FrameLayout.LayoutParams(dp(context, 24), dp(context, 24)));
            icon.setImageResource(iconId);
            ColorStateList tint = nativeIconTint(context, anchor);
            if (tint != null) icon.setImageTintList(tint);
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            rowClass.getMethod("m", View.class).invoke(row, icon);
            rowClass.getMethod("setLeadingItemVisibility", int.class).invoke(row, View.VISIBLE);

            row.setId(View.NO_ID);
            row.setTag(ENTRY_TAG);
            row.setContentDescription(TITLE);
            row.setFocusable(true);
            row.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            row.setOnClickListener(view -> show(context));
            parent.addView(row, parent.indexOfChild(anchor) + 1);
        } catch (ReflectiveOperationException | RuntimeException incompatibleHost) {
            // A changed Zalo widget ABI must not crash the host settings screen.
            // Never fall back to an unrelated icon or a text-character chevron.
        }
    }

    private static ColorStateList nativeIconTint(Context context, View anchor) {
        int attribute = context.getResources().getIdentifier("icon_01", "attr", context.getPackageName());
        TypedValue color = new TypedValue();
        if (attribute != 0 && context.getTheme().resolveAttribute(attribute, color, true)) {
            if (color.resourceId != 0) return context.getColorStateList(color.resourceId);
            if (color.type >= TypedValue.TYPE_FIRST_COLOR_INT && color.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return ColorStateList.valueOf(color.data);
            }
        }
        // Some Zalo themes apply colors directly to the row rather than the Context.
        int titleId = context.getResources().getIdentifier("list_title", "id", context.getPackageName());
        View title = titleId == 0 ? null : anchor.findViewById(titleId);
        return title instanceof TextView ? ((TextView) title).getTextColors() : null;
    }

    private static void show(Context context) {
        Locale locale = context.getResources().getConfiguration().getLocales().get(0);
        boolean vietnamese = "vi".equals(locale.getLanguage());
        String message = vietnamese
            ? "TP75 · 0.1.1\n\nChưa có tính năng tùy chọn. Các tính năng đã chọn sẽ được thêm vào đây."
            : "TP75 · 0.1.1\n\nNo optional features yet. Selected features will be added here.";
        new AlertDialog.Builder(context)
            .setTitle(TITLE)
            .setMessage(message)
            .setPositiveButton(vietnamese ? "Đóng" : "Close", (dialog, which) -> dialog.dismiss())
            .show();
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
