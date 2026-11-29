/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.extension.zalo;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.widget.LinearLayout;
import android.widget.Switch;
import tp75.extension.zalo.call.CallRecorder;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.Locale;

/** TP75 settings entry, native icon appearance and optional automatic recording switch. */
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
            matchNativeIcon(icon, anchor);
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

    private static ImageView leadingIcon(View view) {
        if (view instanceof ImageView && ((ImageView) view).getDrawable() != null
                && view.getVisibility() == View.VISIBLE
                && ((ImageView) view).getDrawable().getIntrinsicWidth() >= dp(view.getContext(), 20)) {
            return (ImageView) view; // Exclude the smaller trailing chevron.
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ImageView icon = leadingIcon(group.getChildAt(i));
                if (icon != null) return icon;
            }
        }
        return null;
    }

    private static void matchNativeIcon(ImageView icon, View anchor) {
        ImageView sample = leadingIcon(anchor);
        if (sample == null) return;
        // Copy what the neighboring Zalo row actually renders, not a theme attribute guess.
        if (sample.getImageTintList() != null) {
            icon.setImageTintList(sample.getImageTintList());
            icon.setImageTintMode(sample.getImageTintMode());
            return;
        }
        if (sample.getColorFilter() != null) {
            icon.setColorFilter(sample.getColorFilter());
            return;
        }
        // Zalo can put the color directly inside the vector rather than ImageView tint.
        Drawable drawable = sample.getDrawable();
        Bitmap bitmap = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888);
        Rect bounds = new Rect(drawable.getBounds());
        try {
            drawable.setBounds(0, 0, 48, 48);
            drawable.draw(new Canvas(bitmap));
            java.util.HashMap<Integer, Integer> counts = new java.util.HashMap<>();
            int chosen = Color.TRANSPARENT;
            int largest = 0;
            for (int y = 0; y < 48; y++) for (int x = 0; x < 48; x++) {
                int pixel = bitmap.getPixel(x, y);
                if (Color.alpha(pixel) < 128) continue;
                int color = pixel | 0xff000000;
                int count = counts.containsKey(color) ? counts.get(color) + 1 : 1;
                counts.put(color, count);
                if (count > largest) { chosen = color; largest = count; }
            }
            if (largest > 0) icon.setImageTintList(ColorStateList.valueOf(chosen));
        } finally {
            drawable.setBounds(bounds);
            bitmap.recycle();
        }
    }

    // Rewritten to true only when Automatic call recording is included in the APK.
    public static boolean hasCallRecording() { return false; }

    private static void show(Context context) {
        Locale locale = context.getResources().getConfiguration().getLocales().get(0);
        boolean vietnamese = "vi".equals(locale.getLanguage());
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(context, 24), dp(context, 12), dp(context, 24), dp(context, 12));
        TextView info = new TextView(context);
        info.setText("TP75 · 0.2.0");
        content.addView(info);
        if (hasCallRecording()) {
            Switch toggle = new Switch(context);
            toggle.setText(vietnamese ? "Tự động ghi âm cuộc gọi 1–1" : "Automatically record 1-to-1 calls");
            toggle.setMinHeight(dp(context, 48));
            toggle.setChecked(CallRecorder.enabled(context));
            toggle.setOnCheckedChangeListener((button, checked) -> CallRecorder.setEnabled(context, checked));
            content.addView(toggle, new LinearLayout.LayoutParams(-1, -2));
            TextView note = new TextView(context);
            note.setText(vietnamese
                ? "Khi bật: ghi sau khi kết nối, dừng và lưu khi kết thúc. Tắt sẽ dừng bản đang ghi.\nLưu tại Music/TP75Recordings."
                : "When enabled: record connected calls and save when they end. Turning off stops the current recording.\nSaved in Music/TP75Recordings.");
            content.addView(note);
        } else {
            TextView note = new TextView(context);
            note.setText(vietnamese ? "Chưa chọn bản vá ghi âm cuộc gọi." : "Call recording patch is not selected.");
            content.addView(note);
        }
        new AlertDialog.Builder(context)
            .setTitle(TITLE)
            .setView(content)
            .setPositiveButton(vietnamese ? "Đóng" : "Close", (dialog, which) -> dialog.dismiss())
            .show();
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
