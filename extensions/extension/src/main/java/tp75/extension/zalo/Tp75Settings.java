/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.extension.zalo;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;


/** TP75 settings entry, native icon appearance and optional automatic recording switch. */
public final class Tp75Settings {
    private static final String ENTRY_TAG = "tp75-settings-entry";
    public static String title(Context context) {
        return "vi".equals(context.getResources().getConfiguration().getLocales().get(0).getLanguage())
            ? "Cài đặt TP75" : "TP75 Settings";
    }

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
            row.setOnClickListener(view -> Tp75SettingsPage.show(context, anchor));
            addEntryDivider(row);
            parent.addView(row, parent.indexOfChild(anchor) + 1);
            // Zalo applies some icon appearance while laying out the native row.
            row.post(() -> matchNativeIcon(icon, anchor));
        } catch (ReflectiveOperationException | RuntimeException incompatibleHost) {
            // A changed Zalo widget ABI must not crash the host settings screen.
            // Never fall back to an unrelated icon or a text-character chevron.
        }
    }

    private static void addEntryDivider(View row) {
        int color = Tp75SettingsPage.themeColor(row.getContext(), "divider_01",
            Tp75SettingsPage.isDark(row) ? 0xff353535 : 0xffe5e5e5);
        int titleId = row.getResources().getIdentifier("list_title", "id", row.getContext().getPackageName());
        Drawable line = new Drawable() {
            private final Paint paint = new Paint();
            private final Rect titleBounds = new Rect();

            @Override public void draw(Canvas canvas) {
                Rect bounds = getBounds();
                boolean rtl = row.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
                int start = dp(row.getContext(), 56);
                View title = titleId == 0 ? null : row.findViewById(titleId);
                if (row instanceof ViewGroup && title != null && title.getWidth() > 0) {
                    title.getDrawingRect(titleBounds);
                    ((ViewGroup) row).offsetDescendantRectToMyCoords(title, titleBounds);
                    start = rtl ? row.getWidth() - titleBounds.right : titleBounds.left;
                }
                start = Math.max(0, Math.min(start, bounds.width()));
                // Separate Privacy from TP75 as well as the end of this native row.
                // Match the title edge, leave the icon slot clear, and preserve the parent layout.
                canvas.drawRect(rtl ? bounds.left : bounds.left + start, bounds.top,
                    rtl ? bounds.right - start : bounds.right, bounds.top + 1, paint);
                canvas.drawRect(rtl ? bounds.left : bounds.left + start, bounds.bottom - 1,
                    rtl ? bounds.right - start : bounds.right, bounds.bottom, paint);
            }

            @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
            @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
            { paint.setColor(color); }
        };
        Drawable foreground = row.getForeground();
        row.setForeground(foreground == null ? line : new LayerDrawable(new Drawable[]{foreground, line}));
    }

    static void matchNativeIcon(ImageView icon, View anchor) {
        int fallback = Tp75SettingsPage.isDark(anchor) ? 0xFF3D8BFF : 0xFF0068FF;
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

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
