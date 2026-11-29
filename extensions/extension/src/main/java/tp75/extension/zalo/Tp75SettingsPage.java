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
import android.widget.FrameLayout;
import android.widget.TextView;
import android.graphics.Typeface;
import tp75.extension.zalo.call.CallRecorder;
import tp75.extension.zalo.ads.AdHooks;

/** A full-window page like Nezumi, not an AlertDialog/card popup. */
public final class Tp75SettingsPage {
    private Tp75SettingsPage() { }

    public static void show(Context context, View anchor) {
        Typography typography = new Typography(anchor);
        Typography headerTypography = Typography.header(anchor, typography);
        boolean dark = isDark(anchor);
        boolean vi = "vi".equals(context.getResources().getConfiguration().getLocales().get(0).getLanguage());
        int surface = themeColor(context, "layer_background", dark ? 0xff161616 : Color.WHITE);
        int text = dark ? 0xffeeeeee : 0xff222222;
        int secondary = dark ? 0xffb8b8b8 : 0xff606060;
        int section = dark ? Color.BLACK : 0xfff2f3f5;
        int groupTitle = dark ? 0xff9fc4ee : 0xff0068cf;
        int header = themeColor(context, "header_blue_container", dark ? 0xff202020 : 0xff008dfa);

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
        bar.addView(back, new LinearLayout.LayoutParams(dp(context, 48), -1));
        TextView title = headerTypography.label(context, Tp75Settings.title(context), Color.WHITE, 16);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setPadding(dp(context, 8), 0, dp(context, 16), 0);
        bar.addView(title, new LinearLayout.LayoutParams(0, -1, 1));
        screen.addView(bar, new LinearLayout.LayoutParams(-1, dp(context, 48)));

        ScrollView scroll = new ScrollView(context);
        scroll.setBackgroundColor(surface);
        scroll.setFillViewport(true);
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        boolean hasAds = Tp75Settings.hasMessageAds() || Tp75Settings.hasFeedAds()
            || Tp75Settings.hasSuggestedVideos() || Tp75Settings.hasPromoNotifications();
        if (hasAds) {
            group(content, context, typography, vi ? "Quảng cáo và đề xuất" : "Ads and suggestions", groupTitle, section);
            if (Tp75Settings.hasMessageAds()) {
                content.addView(toggleRow(context, anchor, typography, vi ? "Ẩn quảng cáo Tin nhắn" : "Hide chat list ads",
                    AdHooks.enabled(context, AdHooks.MESSAGES), text,
                    (button, checked) -> AdHooks.setEnabled(context, AdHooks.MESSAGES, checked)));
            }
            if (Tp75Settings.hasFeedAds()) {
                content.addView(toggleRow(context, anchor, typography, vi ? "Ẩn quảng cáo Nhật ký" : "Hide feed ads",
                    AdHooks.enabled(context, AdHooks.FEED), text,
                    (button, checked) -> AdHooks.setEnabled(context, AdHooks.FEED, checked)));
            }
            if (Tp75Settings.hasSuggestedVideos()) {
                content.addView(toggleRow(context, anchor, typography, vi ? "Ẩn đề xuất Zalo Video" : "Hide suggested Zalo Video",
                    AdHooks.enabled(context, AdHooks.VIDEOS), text,
                    (button, checked) -> AdHooks.setEnabled(context, AdHooks.VIDEOS, checked)));
            }
            if (Tp75Settings.hasPromoNotifications()) {
                content.addView(toggleRow(context, anchor, typography, vi ? "Lọc thông báo Nhật ký và Video" : "Filter Timeline and Video notifications",
                    AdHooks.enabled(context, AdHooks.NOTIFICATIONS), text,
                    (button, checked) -> AdHooks.setEnabled(context, AdHooks.NOTIFICATIONS, checked)));
            }
            note(content, context, typography, vi
                ? "Tải lại Tin nhắn/Nhật ký hoặc mở lại Zalo để cập nhật nội dung. Lọc thông báo chỉ áp dụng cho thông báo Nhật ký, Story và Zalo Video mới."
                : "Refresh Messages/Feed or reopen Zalo to update content. Notification filtering applies to new Timeline, Story and Zalo Video notifications.", secondary);
        }
        if (Tp75Settings.hasBusinessBox() || Tp75Settings.hasMediaBox()) {
            group(content, context, typography, vi ? "Giao diện Tin nhắn" : "Messages appearance", groupTitle, section);
            if (Tp75Settings.hasBusinessBox()) {
                content.addView(toggleRow(context, anchor, typography, vi ? "Ẩn hộp Doanh nghiệp" : "Hide Business Box",
                    NezumiOptions.enabled(context, NezumiOptions.BUSINESS), text,
                    (button, checked) -> NezumiOptions.setEnabled(context, NezumiOptions.BUSINESS, checked)));
            }
            if (Tp75Settings.hasMediaBox()) {
                content.addView(toggleRow(context, anchor, typography, vi ? "Ẩn hộp Media" : "Hide Media Box",
                    NezumiOptions.enabled(context, NezumiOptions.MEDIA), text,
                    (button, checked) -> NezumiOptions.setEnabled(context, NezumiOptions.MEDIA, checked)));
            }
            note(content, context, typography, vi ? "Chỉ ẩn hộp trên danh sách, không xóa nội dung. Tải lại Tin nhắn hoặc mở lại Zalo sau khi đổi."
                : "Only hides the list boxes; content is not deleted. Refresh Messages or reopen Zalo after changing.", secondary);
        }
        if (Tp75Settings.hasTypingPrivacy() || Tp75Settings.hasReadReceipts()) {
            group(content, context, typography, vi ? "Riêng tư khi nhắn tin" : "Chat privacy", groupTitle, section);
            if (Tp75Settings.hasTypingPrivacy()) {
                content.addView(toggleRow(context, anchor, typography, vi ? "Ẩn trạng thái đang soạn tin" : "Hide typing status",
                    NezumiOptions.enabled(context, NezumiOptions.TYPING), text,
                    (button, checked) -> NezumiOptions.setEnabled(context, NezumiOptions.TYPING, checked)));
                note(content, context, typography, vi ? "Ẩn tín hiệu đang soạn gửi đi trong chat cá nhân và nhóm."
                    : "Suppresses your outgoing text-typing signal in direct and group chats.", secondary);
            }
            if (Tp75Settings.hasReadReceipts()) {
                content.addView(toggleRow(context, anchor, typography, vi ? "Ẩn trạng thái đã xem" : "Hide read receipts",
                    NezumiOptions.enabled(context, NezumiOptions.READ_RECEIPTS), text,
                    (button, checked) -> NezumiOptions.setEnabled(context, NezumiOptions.READ_RECEIPTS, checked)));
                content.addView(toggleRow(context, anchor, typography, vi ? "Hiện nút Đánh dấu đã xem" : "Show Mark as read button",
                    NezumiOptions.isMarkAsReadButtonShown(context), text,
                    (button, checked) -> NezumiOptions.setEnabled(context, NezumiOptions.MARK_READ_BUTTON, checked)));
                note(content, context, typography, vi ? "Giữ tín hiệu giao tin. Khi ẩn đã xem, nút trên thanh chat cho phép bạn gửi đã xem chủ động. Mở lại cuộc trò chuyện sau khi đổi hiển thị nút."
                    : "Keeps delivery acknowledgements. While receipts are hidden, the chat toolbar button lets you send one manually. Reopen the conversation after changing button visibility.", secondary);
            }
        }
        if (Tp75Settings.hasOriginalPhotos() || Tp75Settings.hasExternalLinks()) {
            group(content, context, typography, vi ? "Ảnh và liên kết" : "Photos and links", groupTitle, section);
            if (Tp75Settings.hasOriginalPhotos()) {
                content.addView(toggleRow(context, anchor, typography, vi ? "Gửi ảnh chất lượng gốc" : "Send photos in original quality",
                    NezumiOptions.enabled(context, NezumiOptions.ORIGINAL_PHOTOS), text,
                    (button, checked) -> NezumiOptions.setEnabled(context, NezumiOptions.ORIGINAL_PHOTOS, checked)));
                note(content, context, typography, vi ? "Mở tùy chọn ảnh gốc và chọn mặc định. Vẫn đổi được chất lượng khi gửi; mở lại cuộc trò chuyện nếu đang lưu lựa chọn cũ."
                    : "Unlocks original quality and selects it by default. The normal picker remains available; reopen the chat if an old choice is cached.", secondary);
            }
            if (Tp75Settings.hasExternalLinks()) {
                content.addView(toggleRow(context, anchor, typography, vi ? "Mở liên kết bằng trình duyệt ngoài" : "Open links in external browser",
                    NezumiOptions.enabled(context, NezumiOptions.EXTERNAL_LINKS), text,
                    (button, checked) -> NezumiOptions.setEnabled(context, NezumiOptions.EXTERNAL_LINKS, checked)));
                note(content, context, typography, vi ? "Cần chọn thêm: Cài đặt Zalo → Quyền riêng tư → Chọn cách mở link → Mở bằng trình duyệt web. Link zalo.me/zaloapp.com vẫn mở trong Zalo."
                    : "Also choose Zalo Settings → Privacy → Link opening method → Web browser. Links to zalo.me/zaloapp.com stay in Zalo.", secondary);
            }
        }

        if (Tp75Settings.hasCallRecording()) {
            group(content, context, typography, vi ? "Cuộc gọi" : "Calls", groupTitle, section);
            content.addView(toggleRow(context, anchor, typography,
                vi ? "Tự động ghi âm cuộc gọi 1–1" : "Automatically record 1-to-1 calls",
                CallRecorder.enabled(context), text,
                (button, checked) -> CallRecorder.setEnabled(context, checked)));
            note(content, context, typography, vi
                ? "Ghi sau khi kết nối. Khi ghi: logo đỏ, REC dưới thời gian cuộc gọi. Tắt để dừng và lưu đoạn đã thu."
                : "Record connected calls. A red logo and REC below the call timer indicate recording. Turn off to stop and save the segment.", secondary);
            TextView storage = typography.label(context, vi ? "Nơi lưu bản ghi" : "Recording location", text, 16);
            storage.setPadding(dp(context, 16), dp(context, 8), dp(context, 16), dp(context, 8));
            content.addView(storage);
            TextView path = typography.label(context, "Music/TP75Recordings", secondary, 14);
            path.setTextIsSelectable(true);
            path.setPadding(dp(context, 16), 0, dp(context, 16), dp(context, 16));
            content.addView(path);
        }
        if (!hasAds && !Tp75Settings.hasCallRecording() && !Tp75Settings.hasBusinessBox()
                && !Tp75Settings.hasMediaBox() && !Tp75Settings.hasTypingPrivacy()
                && !Tp75Settings.hasReadReceipts() && !Tp75Settings.hasOriginalPhotos() && !Tp75Settings.hasExternalLinks()) {
            note(content, context, typography, vi ? "Chưa chọn tính năng bổ sung trong Morphe." : "No optional features selected in Morphe.", text);
        }
        group(content, context, typography, vi ? "Thông tin phiên bản" : "Version information", groupTitle, section);
        note(content, context, typography, "TP75 · 0.7.0", secondary);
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

    private static void group(LinearLayout content, Context context, Typography typography, String caption, int color, int section) {
        // Stock Messages starts immediately with a heading; gaps separate subsequent groups only.
        if (content.getChildCount() != 0) {
            View gap = new View(context);
            gap.setBackgroundColor(section);
            content.addView(gap, new LinearLayout.LayoutParams(-1, dp(context, 8)));
        }
        TextView heading = typography.label(context, caption, color, 14);
        heading.setTypeface(heading.getTypeface(), Typeface.BOLD);
        heading.setPadding(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 10));
        heading.setAccessibilityHeading(true);
        content.addView(heading);
    }

    private static void note(LinearLayout content, Context context, Typography typography, String caption, int color) {
        TextView note = typography.label(context, caption, color, 14);
        note.setPadding(dp(context, 16), dp(context, 4), dp(context, 16), dp(context, 12));
        content.addView(note);
    }

    private static View toggleRow(Context context, View anchor, Typography typography, String caption,
                                  boolean checked, int color, CompoundButton.OnCheckedChangeListener listener) {
        // Instantiate the design-system Switch itself, rather than the settings row's optional
        // switch API (which can select a different style) or Android's platform Switch.
        CompoundButton toggle = zaloSwitch(context, isDark(anchor));
        toggle.setContentDescription(caption);
        toggle.setChecked(checked);
        toggle.setOnCheckedChangeListener(listener);
        toggle.setFocusable(true);
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(context, 16), 0, dp(context, 16), 0);
        row.setMinimumHeight(dp(context, 54));
        TextView title = typography.label(context, caption, color, 16);
        title.setSingleLine(false);
        title.setPadding(0, dp(context, 12), 0, dp(context, 12));
        title.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        FrameLayout touchArea = new FrameLayout(context);
        touchArea.setMinimumHeight(dp(context, 48));
        FrameLayout.LayoutParams control = new FrameLayout.LayoutParams(-2, -2, Gravity.END | Gravity.CENTER_VERTICAL);
        touchArea.addView(toggle, control);
        LinearLayout.LayoutParams trailing = new LinearLayout.LayoutParams(dp(context, 48), -2);
        trailing.leftMargin = dp(context, 12);
        row.addView(touchArea, trailing);
        View.OnClickListener change = view -> toggle.setChecked(!toggle.isChecked());
        row.setOnClickListener(change);
        touchArea.setOnClickListener(change);
        // Expose the checked state once through CompoundButton; the whole row remains tappable.
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        touchArea.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        TypedValue ripple = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
            row.setBackgroundResource(ripple.resourceId);
        }
        row.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        LinearLayout wrapper = new LinearLayout(context);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.addView(row);
        View divider = new View(context);
        divider.setBackgroundColor(themeColor(context, "divider_01", isDark(anchor) ? 0xff353535 : 0xffe5e5e5));
        LinearLayout.LayoutParams line = new LinearLayout.LayoutParams(-1, 1);
        line.leftMargin = dp(context, 16);
        wrapper.addView(divider, line);
        return wrapper;
    }

    private static CompoundButton zaloSwitch(Context context, boolean dark) {
        try {
            Class<?> type = Class.forName("com.zing.zalo.zdesign.component.Switch");
            CompoundButton toggle;
            try { toggle = (CompoundButton) type.getConstructor(Context.class).newInstance(context); }
            catch (NoSuchMethodException noContextConstructor) {
                toggle = (CompoundButton) type.getConstructor(Context.class, android.util.AttributeSet.class)
                    .newInstance(context, null);
            }
            int unspecified = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
            toggle.measure(unspecified, unspecified);
            if (toggle.getMeasuredWidth() > 0 && toggle.getMeasuredHeight() > 0) return toggle;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailableNativeSwitch) {
            // Keep the switch pill shape if this pinned host API is unavailable.
        }
        return new ZaloToggle(context, dark);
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

    static int themeColor(Context context, String name, int fallback) {
        int id = context.getResources().getIdentifier(name, "attr", context.getPackageName());
        TypedValue value = new TypedValue();
        if (id == 0 || !context.getTheme().resolveAttribute(id, value, true)) return fallback;
        try { return value.resourceId != 0 ? context.getColor(value.resourceId) : value.data; }
        catch (RuntimeException missingResource) { return fallback; }
    }

    /** Snapshot the stock settings title; no static view/context and no second SP scaling pass. */
    private static final class Typography {
        private final float bodyPx;
        private final Typeface typeface;
        private final float letterSpacing;
        private final float textScaleX;
        private final boolean includeFontPadding;
        private final float lineSpacingExtra;
        private final float lineSpacingMultiplier;

        Typography(View anchor) { this(bodyTitle(anchor)); }

        private Typography(TextView source) {
            float measured = source == null ? 0 : source.getTextSize();
            boolean valid = Float.isFinite(measured) && measured > 0;
            bodyPx = valid ? measured : 0;
            typeface = valid ? source.getTypeface() : null;
            letterSpacing = valid ? source.getLetterSpacing() : 0;
            textScaleX = valid ? source.getTextScaleX() : 1;
            includeFontPadding = !valid || source.getIncludeFontPadding();
            lineSpacingExtra = valid ? source.getLineSpacingExtra() : 0;
            lineSpacingMultiplier = valid ? source.getLineSpacingMultiplier() : 1;
        }

        private static TextView bodyTitle(View anchor) {
            int id = anchor.getResources().getIdentifier("list_title", "id", anchor.getContext().getPackageName());
            View candidate = id == 0 ? null : anchor.findViewById(id);
            return candidate instanceof TextView ? (TextView) candidate : null;
        }

        static Typography header(View anchor, Typography fallback) {
            int[] position = new int[2];
            anchor.getLocationOnScreen(position);
            TextView nativeTitle = findHeader(anchor.getRootView(), position[1], 0);
            return nativeTitle == null ? fallback : new Typography(nativeTitle);
        }

        private static TextView findHeader(View view, int above, int depth) {
            if (depth > 32 || !view.isShown()) return null;
            if (view instanceof TextView) {
                TextView text = (TextView) view;
                String caption = text.getText().toString().trim();
                if (caption.equals("Cài đặt") || caption.equals("Settings")) {
                    int[] position = new int[2];
                    text.getLocationOnScreen(position);
                    if (position[1] < above && text.getTextSize() > 0) return text;
                }
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int index = 0; index < group.getChildCount(); index++) {
                    TextView match = findHeader(group.getChildAt(index), above, depth + 1);
                    if (match != null) return match;
                }
            }
            return null;
        }

        TextView label(Context context, String value, int color, int fallbackSp) {
            TextView text = new TextView(context);
            text.setText(value);
            text.setTextColor(color);
            if (bodyPx > 0) {
                // getTextSize() already includes Zalo's font choice and Android font scale.
                float ratio = fallbackSp / 16f;
                text.setTextSize(TypedValue.COMPLEX_UNIT_PX, bodyPx * ratio);
                text.setTypeface(typeface);
                text.setLetterSpacing(letterSpacing);
                text.setTextScaleX(textScaleX);
                text.setIncludeFontPadding(includeFontPadding);
                text.setLineSpacing(lineSpacingExtra * ratio, lineSpacingMultiplier);
            } else {
                text.setTextSize(TypedValue.COMPLEX_UNIT_SP, fallbackSp);
            }
            return text;
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
