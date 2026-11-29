/* Adapted from Nezumi v1.8.1 ZaloToggle.java, GPLv3. See THIRD-PARTY-NOTICES.md.
 * TP75: 48dp touch area, theme colors, RTL, disabled state and animator cleanup.
 */
package tp75.extension.zalo;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.widget.CompoundButton;

/** Used only when the host design-system Switch cannot be constructed. */
public final class ZaloToggle extends CompoundButton {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF track = new RectF();
    private final int onColor;
    private final int offColor;
    private final int thumbColor;
    private float progress;
    private ValueAnimator animator;

    ZaloToggle(Context context, boolean dark) {
        super(context);
        onColor = Tp75SettingsPage.themeColor(context, "switch_on_track", 0xff0068ff);
        offColor = Tp75SettingsPage.themeColor(context, "switch_off_track", dark ? 0xff585858 : 0xffc4c9cf);
        thumbColor = Tp75SettingsPage.themeColor(context, "switch_handle", 0xffffffff);
        setButtonDrawable(null);
        setBackground(null);
        setClickable(true);
        setFocusable(true);
        progress = isChecked() ? 1f : 0f;
    }

    private int dp(int size) { return Math.round(size * getResources().getDisplayMetrics().density); }

    @Override public CharSequence getAccessibilityClassName() { return "android.widget.Switch"; }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(resolveSize(dp(40), widthSpec), resolveSize(dp(48), heightSpec));
    }

    @Override public void setChecked(boolean checked) {
        boolean changed = checked != isChecked();
        super.setChecked(checked);
        if (!changed) return;
        float target = checked ? 1f : 0f;
        if (animator != null) animator.cancel();
        if (!isAttachedToWindow() || !ValueAnimator.areAnimatorsEnabled()) {
            progress = target;
            invalidate();
            return;
        }
        animator = ValueAnimator.ofFloat(progress, target);
        animator.setDuration(180);
        animator.addUpdateListener(animation -> {
            progress = (float) animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        progress = isChecked() ? 1f : 0f;
        super.onDetachedFromWindow();
    }

    @Override protected void onDraw(Canvas canvas) {
        float width = Math.min(getWidth(), dp(40));
        float height = Math.min(getHeight(), dp(24));
        float top = (getHeight() - height) / 2f;
        float left = (getWidth() - width) / 2f;
        float radius = height / 2f;
        float position = getLayoutDirection() == LAYOUT_DIRECTION_RTL ? 1f - progress : progress;
        paint.setColor(blend(offColor, onColor, progress));
        if (!isEnabled()) paint.setAlpha(110);
        track.set(left, top, left + width, top + height);
        canvas.drawRoundRect(track, radius, radius, paint);
        float thumbRadius = Math.max(0, radius - dp(2));
        float start = left + radius;
        float end = left + width - radius;
        paint.setColor(thumbColor);
        if (!isEnabled()) paint.setAlpha(110);
        canvas.drawCircle(start + (end - start) * position, top + radius, thumbRadius, paint);
    }

    private static int blend(int from, int to, float ratio) {
        int color = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int a = (from >>> shift) & 255;
            int b = (to >>> shift) & 255;
            color |= ((int) (a + (b - a) * ratio)) << shift;
        }
        return color;
    }
}
