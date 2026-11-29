/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.extension.zalo;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;


/** Native TP75 settings entry and navigation into the host settings stack. */
public final class Tp75Settings {
    private static final String ENTRY_TAG = "tp75-settings-entry";
    private static java.lang.ref.WeakReference<Object> pendingHost = new java.lang.ref.WeakReference<>(null);
    public static String title(Context context) {
        return "vi".equals(context.getResources().getConfiguration().getLocales().get(0).getLanguage())
            ? "Cài đặt TP75" : "TP75 Settings";
    }

    private Tp75Settings() { }

    public static void registerHost(Object host) {
        pendingHost = new java.lang.ref.WeakReference<>(host);
    }

    public static void attach(View root, View anchor) {
        // Both hooks run consecutively in SettingV2View.V6 on the UI thread. Consume the host
        // immediately; the static weak reference never owns an Activity or a screen lifecycle.
        Object host = pendingHost.get();
        pendingHost.clear();
        if (host == null) return;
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
            int layout = context.getResources().getIdentifier("setting_v2_view", "layout", context.getPackageName());
            if (layout == 0 || anchor.getId() == View.NO_ID) return;
            android.widget.LinearLayout temporary = new android.widget.LinearLayout(context);
            android.view.LayoutInflater.from(context).inflate(layout, temporary, true);
            View row = temporary.findViewById(anchor.getId());
            if (row == null || !(row.getParent() instanceof ViewGroup)) return;
            ((ViewGroup) row.getParent()).removeView(row);
            Class<?> rowClass = row.getClass();
            rowClass.getMethod("setTitle", CharSequence.class).invoke(row, title(context));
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
            row.setContentDescription(title(context));
            row.setFocusable(true);
            row.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            row.setOnClickListener(view -> openNative(host, context));
            applyEntryDividers(anchor, row);
            parent.addView(row, parent.indexOfChild(anchor) + 1);
            // Zalo applies some icon appearance while laying out the native row.
            row.post(() -> {
                matchNativeIcon(icon, anchor);
                // SettingV2View.T6 marks Privacy as the last original row after the V6 hook.
                // Reapply once after that setup: Privacy now precedes TP75, which ends the group.
                applyEntryDividers(anchor, row);
            });
        } catch (ReflectiveOperationException | RuntimeException incompatibleHost) {
            // A changed Zalo widget ABI must not crash the host settings screen.
            // Never fall back to an unrelated icon or a text-character chevron.
        }
    }

    private static void openNative(Object host, Context context) {
        try {
            Object navigator = host.getClass().getMethod("V4").invoke(host);
            if (navigator == null) throw new IllegalStateException("Missing native navigator");
            navigator.getClass().getMethod("R0", Class.class, android.os.Bundle.class,
                int.class, String.class, int.class, boolean.class)
                .invoke(navigator, Tp75SettingsView.class, null, 0, "TP75Settings", 1, true);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError incompatibleNavigation) {
            android.widget.Toast.makeText(context, "Không mở được trang cài đặt TP75", android.widget.Toast.LENGTH_LONG).show();
        }
    }

    private static void applyEntryDividers(View privacy, View tp75) {
        try {
            Object divider = privacy.getClass().getMethod("getDivider").invoke(privacy);
            if (divider instanceof View) ((View) divider).setVisibility(View.VISIBLE);
            Object trailingDivider = tp75.getClass().getMethod("getDivider").invoke(tp75);
            if (trailingDivider instanceof View) ((View) trailingDivider).setVisibility(View.GONE);
        } catch (ReflectiveOperationException | RuntimeException unavailableDivider) {
            // Never draw a second divider on top of a changed host component.
        }
    }

    static void matchNativeIcon(ImageView icon, View anchor) {
        int fallback = isDark(anchor) ? 0xFF3D8BFF : 0xFF0068FF;
        int chosen = fallback;
        int width = Math.min(anchor.getWidth(), dp(anchor.getContext(), 64));
        int height = Math.min(anchor.getHeight(), dp(anchor.getContext(), 96));
        if (width > 0 && height > 0) {
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            try {
                Canvas canvas = new Canvas(bitmap);
                if (anchor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) {
                    canvas.translate(width - anchor.getWidth(), 0);
                }
                // Render only the leading slot. This includes custom native Views,
                // drawable tint, ImageView filters and theme transforms, without
                // requiring the leading element to be an ImageView.
                anchor.draw(canvas);
                int[] pixels = new int[width * height];
                bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
                chosen = IconPalette.leadingColor(pixels, fallback);
            } catch (RuntimeException incompatibleDrawable) {
                // Keep the visible Zalo-style blue fallback, never the default black vector.
            } finally {
                bitmap.recycle();
            }
        }
        icon.clearColorFilter();
        icon.setImageTintList(ColorStateList.valueOf(chosen));
        icon.setImageTintMode(android.graphics.PorterDuff.Mode.SRC_IN);
    }

    // Rewritten to true only when Automatic call recording is included in the APK.
    public static boolean hasCallRecording() { return false; }
    public static boolean hasMessageAds() { return false; }
    public static boolean hasFeedAds() { return false; }
    public static boolean hasSuggestedVideos() { return false; }
    public static boolean hasPromoNotifications() { return false; }
    public static boolean hasBusinessBox() { return false; }
    public static boolean hasMediaBox() { return false; }
    public static boolean hasTypingPrivacy() { return false; }
    public static boolean hasReadReceipts() { return false; }
    public static boolean hasOriginalPhotos() { return false; }
    public static boolean hasExternalLinks() { return false; }

    static boolean isDark(View reference) {
        int id = reference.getResources().getIdentifier("list_title", "id", reference.getContext().getPackageName());
        View label = id == 0 ? null : reference.findViewById(id);
        if (label instanceof android.widget.TextView) {
            int color = ((android.widget.TextView) label).getCurrentTextColor();
            return (android.graphics.Color.red(color) * 299 + android.graphics.Color.green(color) * 587
                + android.graphics.Color.blue(color) * 114) / 1000 > 180;
        }
        return (reference.getResources().getConfiguration().uiMode & 0x30) == 0x20;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
