/* SPDX-License-Identifier: GPL-3.0-only
 * Uses the signed host's BaseSettingView and setting_message_v2_view templates.
 * Native screen adaptation pattern: Zeldris v1.14.0; see THIRD-PARTY-NOTICES.md.
 */
package tp75.extension.zalo;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import tp75.extension.zalo.ads.AdHooks;
import tp75.extension.zalo.call.CallRecorder;

/** Content only. Zalo owns the window, header, back navigation, scrolling and system insets. */
public final class Tp75SettingsPage {
    private Tp75SettingsPage() { }

    public static View build(LinearLayout parent) {
        Context context = parent.getContext();
        boolean vi = "vi".equals(context.getResources().getConfiguration().getLocales().get(0).getLanguage());
        try {
            Rows rows = new Rows(parent);
            if (Tp75Settings.hasMessageAds() || Tp75Settings.hasFeedAds()
                    || Tp75Settings.hasSuggestedVideos() || Tp75Settings.hasPromoNotifications()) {
                rows.group(vi ? "Quảng cáo và đề xuất" : "Ads and suggestions");
                if (Tp75Settings.hasMessageAds()) rows.ad(vi ? "Ẩn quảng cáo Tin nhắn" : "Hide chat list ads", "", AdHooks.MESSAGES);
                if (Tp75Settings.hasFeedAds()) rows.ad(vi ? "Ẩn quảng cáo Nhật ký" : "Hide feed ads", "", AdHooks.FEED);
                if (Tp75Settings.hasSuggestedVideos()) rows.ad(vi ? "Ẩn đề xuất Zalo Video" : "Hide suggested Zalo Video", "", AdHooks.VIDEOS);
                if (Tp75Settings.hasPromoNotifications()) rows.ad(vi ? "Lọc thông báo Nhật ký và Video" : "Filter Timeline and Video notifications",
                    vi ? "Áp dụng cho thông báo Nhật ký/Story và Video mới" : "Applies to new Timeline/Story and Video notifications", AdHooks.NOTIFICATIONS);
            }
            if (Tp75Settings.hasBusinessBox() || Tp75Settings.hasMediaBox()) {
                rows.group(vi ? "Giao diện Tin nhắn" : "Messages appearance");
                String refresh = vi ? "Mở lại Tin nhắn để áp dụng" : "Reopen Messages to apply";
                if (Tp75Settings.hasBusinessBox()) rows.option(vi ? "Ẩn hộp Doanh nghiệp" : "Hide Business Box", refresh, NezumiOptions.BUSINESS);
                if (Tp75Settings.hasMediaBox()) rows.option(vi ? "Ẩn hộp Media" : "Hide Media Box", refresh, NezumiOptions.MEDIA);
            }
            if (Tp75Settings.hasTypingPrivacy() || Tp75Settings.hasReadReceipts()) {
                rows.group(vi ? "Riêng tư khi nhắn tin" : "Chat privacy");
                if (Tp75Settings.hasTypingPrivacy()) rows.option(vi ? "Ẩn trạng thái đang soạn tin" : "Hide typing status",
                    vi ? "Chat cá nhân và nhóm" : "Direct and group chats", NezumiOptions.TYPING);
                if (Tp75Settings.hasReadReceipts()) {
                    rows.option(vi ? "Ẩn trạng thái đã xem" : "Hide read receipts",
                        vi ? "Giữ xác nhận giao tin" : "Keep delivery acknowledgements", NezumiOptions.READ_RECEIPTS);
                    rows.toggle(vi ? "Hiện nút Đánh dấu đã xem" : "Show Mark as read button",
                        vi ? "Gửi đã xem chủ động khi đang ẩn; mở lại chat để cập nhật nút" : "Send a receipt manually while hidden; reopen chat to refresh the button",
                        NezumiOptions.isMarkAsReadButtonShown(context),
                        (button, checked) -> NezumiOptions.setEnabled(context, NezumiOptions.MARK_READ_BUTTON, checked));
                }
            }
            if (Tp75Settings.hasOriginalPhotos() || Tp75Settings.hasExternalLinks()) {
                rows.group(vi ? "Ảnh và liên kết" : "Photos and links");
                if (Tp75Settings.hasOriginalPhotos()) rows.option(vi ? "Gửi ảnh chất lượng gốc" : "Send photos in original quality",
                    vi ? "Chọn ảnh gốc mặc định, vẫn đổi được chất lượng khi gửi" : "Default to original; the quality picker remains available", NezumiOptions.ORIGINAL_PHOTOS);
                if (Tp75Settings.hasExternalLinks()) rows.option(vi ? "Mở liên kết bằng trình duyệt ngoài" : "Open links in external browser",
                    vi ? "Chọn thêm Mở bằng trình duyệt web trong Quyền riêng tư Zalo" : "Also select Web browser in Zalo Privacy settings", NezumiOptions.EXTERNAL_LINKS);
            }
            if (Tp75Settings.hasCallRecording()) {
                rows.group(vi ? "Cuộc gọi" : "Calls");
                rows.toggle(vi ? "Tự động ghi âm cuộc gọi 1–1" : "Automatically record 1-to-1 calls",
                    vi ? "Ghi sau khi kết nối; logo đỏ và REC báo đang ghi" : "Record after connecting; red logo and REC indicate recording",
                    CallRecorder.enabled(context), (button, checked) -> CallRecorder.setEnabled(context, checked));
                rows.info(vi ? "Nơi lưu bản ghi" : "Recording location", "Music/TP75Recordings");
            }
            rows.group(vi ? "Thông tin phiên bản" : "Version information");
            rows.info(vi ? "Phiên bản bản vá" : "Patch version", "TP75 · 0.8.0");
            rows.finish();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError incompatibleHost) {
            // No approximate alternate page: keep Zalo's native frame and report the unavailable content.
            Toast.makeText(context, vi ? "Không tạo được nội dung cài đặt TP75" : "TP75 settings content unavailable", Toast.LENGTH_LONG).show();
        }
        return parent;
    }

    public static void onReady(View root) {
        try {
            int id = root.getResources().getIdentifier("zds_action_bar", "id", root.getContext().getPackageName());
            View bar = id == 0 ? null : root.findViewById(id);
            if (bar != null) bar.getClass().getMethod("setMiddleTitle", String.class)
                .invoke(bar, Tp75Settings.title(root.getContext()));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailableActionBar) {
            // Preserve the host's own action bar lifecycle and back behavior.
        }
    }

    private static final class Rows {
        private final LinearLayout parent;
        private final Context context;
        private final int template;
        private final int rowId;
        private View previous;
        private boolean grouped;

        Rows(LinearLayout parent) {
            this.parent = parent;
            this.context = parent.getContext();
            template = context.getResources().getIdentifier("setting_message_v2_view", "layout", context.getPackageName());
            rowId = context.getResources().getIdentifier("itemSuggestSticker", "id", context.getPackageName());
            if (template == 0 || rowId == 0) throw new IllegalStateException("Native Messages template unavailable");
        }

        private LinearLayout inflate() {
            LinearLayout temporary = new LinearLayout(context);
            temporary.setOrientation(LinearLayout.VERTICAL);
            LayoutInflater.from(context).inflate(template, temporary, true);
            return temporary;
        }

        private View detach(View view) {
            if (view == null || !(view.getParent() instanceof ViewGroup)) throw new IllegalStateException("Missing template child");
            ((ViewGroup) view.getParent()).removeView(view);
            return view;
        }

        void group(String title) throws ReflectiveOperationException {
            finish();
            LinearLayout temporary = inflate();
            if (grouped) {
                View separator = null;
                for (int index = 0; index < temporary.getChildCount(); index++) {
                    View candidate = temporary.getChildAt(index);
                    if (candidate.getClass() == View.class) { separator = candidate; break; }
                }
                parent.addView(detach(separator));
            }
            View candidate = temporary.getChildAt(0);
            if (!(candidate instanceof TextView)) throw new IllegalStateException("Native Messages group header changed");
            TextView header = (TextView) detach(candidate);
            header.setText(title);
            header.setAccessibilityHeading(true);
            parent.addView(header);
            grouped = true;
        }

        private View row(String title, String subtitle) throws ReflectiveOperationException {
            View row = detach(inflate().findViewById(rowId));
            row.setId(View.NO_ID);
            Class<?> type = row.getClass();
            type.getMethod("setTitle", CharSequence.class).invoke(row, title);
            type.getMethod("setSubtitle", CharSequence.class).invoke(row, subtitle);
            type.getMethod("setShowChevronRight", boolean.class).invoke(row, false);
            // XML inflation runs onFinishInflate: native trailing container, title/subtitle and divider are initialized.
            parent.addView(row);
            previous = row;
            return row;
        }

        void toggle(String title, String subtitle, boolean checked, CompoundButton.OnCheckedChangeListener listener)
                throws ReflectiveOperationException {
            View row = row(title, subtitle);
            Class<?> type = row.getClass();
            type.getMethod("setSwitch", boolean.class).invoke(row, checked);
            type.getMethod("setCheckedChangeListener", CompoundButton.OnCheckedChangeListener.class).invoke(row, listener);
        }

        void option(String title, String subtitle, String key) throws ReflectiveOperationException {
            toggle(title, subtitle, NezumiOptions.enabled(context, key),
                (button, checked) -> NezumiOptions.setEnabled(context, key, checked));
        }

        void ad(String title, String subtitle, String key) throws ReflectiveOperationException {
            toggle(title, subtitle, AdHooks.enabled(context, key),
                (button, checked) -> AdHooks.setEnabled(context, key, checked));
        }

        void info(String title, String subtitle) throws ReflectiveOperationException {
            View row = row(title, subtitle);
            row.setClickable(false);
            row.setFocusable(false);
        }

        void finish() throws ReflectiveOperationException {
            if (previous != null) {
                Object divider = previous.getClass().getMethod("getDivider").invoke(previous);
                if (divider instanceof View) ((View) divider).setVisibility(View.GONE);
                previous = null;
            }
        }
    }
}
