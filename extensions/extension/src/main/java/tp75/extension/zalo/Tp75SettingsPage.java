/* SPDX-License-Identifier: GPL-3.0-only
 * Full-window page pattern/themeId based on Nezumi v1.8.1 ZaloUi.page();
 * native toggle API names referenced from Zeldris v1.14.0. See THIRD-PARTY-NOTICES.md.
 */
package tp75.extension.zalo;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import java.util.Locale;
import tp75.extension.zalo.call.CallRecorder;

/** A full-window page like Nezumi, not an AlertDialog/card popup. */
public final class Tp75SettingsPage {
    private Tp75SettingsPage() { }

    public static void show(Context context, View anchor) {
        boolean dark = isDark(anchor);
        boolean vi = "vi".equals(context.getResources().getConfiguration().getLocales().get(0).getLanguage());
        int surface = dark ? 0xff161616 : Color.WHITE;
        int text = dark ? 0xffeeeeee : 0xff222222;
        int secondary = dark ? 0xffb8b8b8 : 0xff606060;
        int header = dark ? 0xff202020 : themeColor(context, "header_blue_container", 0xff008dfa);

        Dialog page = new Dialog(context);
        page.requestWindowFeature(Window.FEATURE_NO_TITLE);
        page.setCanceledOnTouchOutside(false);
        LinearLayout screen = new LinearLayout(context);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setBackgroundColor(surface);
        View statusInset = new View(context);
        statusInset.setBackgroundColor(header);
        screen.addView(statusInset, new LinearLayout.LayoutParams(-1, 0));
        LinearLayout bar = new LinearLayout(context);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(header);
        ImageButton back = new ImageButton(context);
        int backId = context.getResources().getIdentifier("zds_ic_arrow_left_line_24", "drawable", context.getPackageName());
        back.setImageResource(backId != 0 ? backId : android.R.drawable.ic_media_previous);
        back.setImageTintList(ColorStateList.valueOf(Color.WHITE));
        back.setBackgroundColor(Color.TRANSPARENT);
        back.setContentDescription(vi ? "Quay lại" : "Back");
        back.setOnClickListener(view -> page.dismiss());
        bar.addView(back, new LinearLayout.LayoutParams(dp(context, 56), -1));
        TextView title = label(context, "TP75 Settings", Color.WHITE, 20);
        title.setGravity(Gravity.CENTER_VERTICAL);
        bar.addView(title, new LinearLayout.LayoutParams(0, -1, 1));
        screen.addView(bar, new LinearLayout.LayoutParams(-1, dp(context, 56)));

        ScrollView scroll = new ScrollView(context);
        scroll.setBackgroundColor(surface);
        scroll.setFillViewport(true);
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        if (Tp75Settings.hasCallRecording()) {
            TextView group = label(context, vi ? "Ghi âm cuộc gọi" : "Call recording", secondary, 14);
            group.setPadding(dp(context, 20), dp(context, 24), dp(context, 20), dp(context, 12));
            content.addView(group);
            content.addView(recordingRow(context, anchor, vi, text), new LinearLayout.LayoutParams(-1, -2));
            TextView note = label(context, vi
                ? "Ghi sau khi cuộc gọi 1–1 kết nối. Khi đang ghi, logo Zalo nhấp đỏ và hiện REC. Tắt sẽ dừng và lưu đoạn đã thu."
                : "Record connected 1-to-1 calls. A red Zalo logo and REC indicate recording. Turning off stops and saves the current segment.",
                secondary, 14);
            note.setPadding(dp(context, 20), dp(context, 12), dp(context, 20), dp(context, 24));
            content.addView(note);
            TextView storage = label(context, vi ? "Nơi lưu bản ghi" : "Recording location", text, 16);
            storage.setPadding(dp(context, 20), 0, dp(context, 20), dp(context, 8));
            content.addView(storage);
            TextView path = label(context, "Music/TP75Recordings", secondary, 14);
            path.setTextIsSelectable(true);
            path.setPadding(dp(context, 20), 0, dp(context, 20), dp(context, 24));
            content.addView(path);
        } else {
            TextView empty = label(context, vi ? "Chưa chọn bản vá ghi âm cuộc gọi." : "Call recording patch is not selected.", text, 16);
            empty.setPadding(dp(context, 20), dp(context, 24), dp(context, 20), dp(context, 24));
            content.addView(empty);
        }
        TextView version = label(context, "TP75 · 0.2.2", secondary, 13);
        version.setPadding(dp(context, 20), dp(context, 16), dp(context, 20), dp(context, 24));
        content.addView(version);
        screen.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        View navigationInset = new View(context);
        navigationInset.setBackgroundColor(surface);
        screen.addView(navigationInset, new LinearLayout.LayoutParams(-1, 0));
        page.setContentView(screen);

        Window window = page.getWindow();
        if (window == null) return;
        window.setBackgroundDrawable(new ColorDrawable(surface));
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setDimAmount(0);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.setStatusBarColor(header);
        window.setNavigationBarColor(surface);
        // Full-window content accounts for system bars itself, including modern edge-to-edge Android.
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            | (dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR));
        screen.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), 0, insets.getSystemWindowInsetRight(), 0);
            if (statusInset.getLayoutParams().height != insets.getSystemWindowInsetTop()) {
                statusInset.setLayoutParams(new LinearLayout.LayoutParams(-1, insets.getSystemWindowInsetTop()));
            }
            if (navigationInset.getLayoutParams().height != insets.getSystemWindowInsetBottom()) {
                navigationInset.setLayoutParams(new LinearLayout.LayoutParams(-1, insets.getSystemWindowInsetBottom()));
            }
            return insets;
        });
        page.show();
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        screen.requestApplyInsets();
    }

    private static View recordingRow(Context context, View anchor, boolean vi, int color) {
        String caption = vi ? "Tự động ghi âm cuộc gọi 1–1" : "Automatically record 1-to-1 calls";
        try {
            Class<?> rowClass = anchor.getClass();
            View row = (View) rowClass.getConstructor(Context.class).newInstance(context);
            rowClass.getMethod("setTitle", CharSequence.class).invoke(row, caption);
            rowClass.getMethod("setShowChevronRight", boolean.class).invoke(row, false);
            rowClass.getMethod("setLeadingItemVisibility", int.class).invoke(row, View.GONE);
            rowClass.getMethod("setSwitch", boolean.class).invoke(row, CallRecorder.enabled(context));
            rowClass.getMethod("setCheckedChangeListener", CompoundButton.OnCheckedChangeListener.class)
                .invoke(row, (CompoundButton.OnCheckedChangeListener) (button, checked) -> CallRecorder.setEnabled(context, checked));
            return row;
        } catch (ReflectiveOperationException | RuntimeException unavailableNativeSwitch) {
            Switch fallback = new Switch(context);
            fallback.setText(caption);
            fallback.setTextColor(color);
            fallback.setMinHeight(dp(context, 56));
            fallback.setPadding(dp(context, 20), dp(context, 12), dp(context, 20), dp(context, 12));
            fallback.setChecked(CallRecorder.enabled(context));
            fallback.setOnCheckedChangeListener((button, checked) -> CallRecorder.setEnabled(context, checked));
            return fallback;
        }
    }

    static boolean isDark(View reference) {
        int id = reference.getResources().getIdentifier("list_title", "id", reference.getContext().getPackageName());
        View label = id == 0 ? null : reference.findViewById(id);
        if (label instanceof TextView) {
            int color = ((TextView) label).getCurrentTextColor();
            return (Color.red(color) * 299 + Color.green(color) * 587 + Color.blue(color) * 114) / 1000 > 180;
        }
        int themeId = themeColor(reference.getContext(), "themeId", -1);
        if (themeId != -1) return themeId == 1;
        return (reference.getResources().getConfiguration().uiMode & 0x30) == 0x20;
    }

    private static int themeColor(Context context, String name, int fallback) {
        int id = context.getResources().getIdentifier(name, "attr", context.getPackageName());
        TypedValue value = new TypedValue();
        if (id == 0 || !context.getTheme().resolveAttribute(id, value, true)) return fallback;
        try { return value.resourceId != 0 ? context.getColor(value.resourceId) : value.data; }
        catch (RuntimeException missingResource) { return fallback; }
    }

    private static TextView label(Context context, String value, int color, int size) {
        TextView text = new TextView(context);
        text.setText(value);
        text.setTextColor(color);
        text.setTextSize(size);
        return text;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
