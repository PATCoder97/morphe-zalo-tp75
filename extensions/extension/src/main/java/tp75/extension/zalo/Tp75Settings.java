/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.extension.zalo;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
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
        int titleId = context.getResources().getIdentifier("list_title", "id", context.getPackageName());
        View titleView = titleId == 0 ? null : anchor.findViewById(titleId);
        TextView nativeTitle = titleView instanceof TextView ? (TextView) titleView : null;

        LinearLayout row = new LinearLayout(context);
        row.setTag(ENTRY_TAG);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(context, 52));
        row.setPaddingRelative(dp(context, 20), dp(context, 12), dp(context, 20), dp(context, 12));
        row.setContentDescription(TITLE);
        row.setFocusable(true);

        TextView title = new TextView(context);
        title.setText(TITLE);
        title.setTextSize(16);
        if (nativeTitle != null) {
            title.setTextColor(nativeTitle.getTextColors());
            title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, nativeTitle.getTextSize());
            title.setTypeface(nativeTitle.getTypeface());
        }
        row.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView arrow = new TextView(context);
        arrow.setText("›");
        arrow.setTextSize(24);
        arrow.setTypeface(Typeface.DEFAULT);
        arrow.setTextColor(title.getTextColors());
        arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(arrow);
        Drawable background = anchor.getBackground();
        if (background != null && background.getConstantState() != null) {
            row.setBackground(background.getConstantState().newDrawable(context.getResources()).mutate());
        }
        row.setOnClickListener(view -> show(context));
        parent.addView(row, parent.indexOfChild(anchor) + 1);
    }

    private static void show(Context context) {
        Locale locale = context.getResources().getConfiguration().getLocales().get(0);
        boolean vietnamese = "vi".equals(locale.getLanguage());
        String message = vietnamese
            ? "TP75 · 0.1.0\n\nChưa có tính năng tùy chọn. Các tính năng đã chọn sẽ được thêm vào đây."
            : "TP75 · 0.1.0\n\nNo optional features yet. Selected features will be added here.";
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
