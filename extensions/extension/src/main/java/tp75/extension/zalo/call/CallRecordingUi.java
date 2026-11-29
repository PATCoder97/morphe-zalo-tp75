/* SPDX-License-Identifier: GPL-3.0-only
 * Logo lifecycle/effect adapted from Zensetting zen.19, extended with TP75 REC label.
 */
package tp75.extension.zalo.call;

import android.graphics.ColorFilter;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.Locale;

public final class CallRecordingUi {
    private static final java.util.WeakHashMap<View, Boolean> ATTACHED = new java.util.WeakHashMap<>();
    private CallRecordingUi() { }

    public static void attach(View view) {
        if (!(view instanceof ImageView) || ATTACHED.containsKey(view)) return;
        ImageView logo = (ImageView) view;
        ATTACHED.put(view, Boolean.TRUE);
        GradientDrawable glow = new GradientDrawable();
        glow.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        glow.setColors(new int[] {0x66FF3548, 0x00FF3548});
        TextView label = new TextView(view.getContext());
        label.setTextColor(0xFFFF3B30);
        label.setTextSize(13);
        label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        label.setGravity(Gravity.CENTER);
        label.setSingleLine(true);
        label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

        Runnable tick = new Runnable() {
            private boolean active;
            private ColorFilter original;
            private android.view.ViewGroup overlayHost;
            private void restore() {
                if (!active) return;
                logo.getOverlay().remove(glow);
                if (overlayHost != null) overlayHost.getOverlay().remove(label);
                overlayHost = null;
                logo.setColorFilter(original);
                active = false;
            }
            @Override public void run() {
                if (!logo.isAttachedToWindow()) { restore(); return; }
                if (logo.isShown() && logo.getWidth() > 0 && CallRecorder.isRecording()) {
                    View root = logo.getRootView();
                    if (!active) {
                        original = logo.getColorFilter();
                        logo.getOverlay().add(glow);
                        if (root instanceof android.view.ViewGroup) {
                            overlayHost = (android.view.ViewGroup) root;
                            overlayHost.getOverlay().add(label);
                        }
                        active = true;
                    }
                    float phase = (CallRecorder.elapsedMs() % 1400) / 1400f;
                    float pulse = (1 - (float) Math.cos(phase * 2 * Math.PI)) / 2;
                    logo.setColorFilter(android.graphics.Color.rgb(255, 48 + Math.round((1-pulse)*70), 62));
                    glow.setBounds(0, 0, logo.getWidth(), logo.getHeight());
                    glow.setGradientRadius(Math.max(1, logo.getWidth() / 2f));
                    glow.setAlpha(100 + Math.round(110 * pulse));
                    long seconds = CallRecorder.elapsedMs() / 1000;
                    label.setText(String.format(Locale.US, "REC %02d:%02d", seconds / 60, seconds % 60));
                    label.measure(View.MeasureSpec.makeMeasureSpec(root.getWidth(), View.MeasureSpec.AT_MOST),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                    int[] position = new int[2];
                    int[] rootPosition = new int[2];
                    logo.getLocationInWindow(position);
                    root.getLocationInWindow(rootPosition);
                    int width = label.getMeasuredWidth();
                    int height = label.getMeasuredHeight();
                    int left = Math.max(0, Math.min(root.getWidth() - width,
                        position[0] - rootPosition[0] + (logo.getWidth() - width) / 2));
                    int top = position[1] - rootPosition[1] + logo.getHeight();
                    top = Math.max(0, Math.min(root.getHeight() - height, top));
                    label.layout(left, top, left + width, top + height);
                } else restore();
                logo.postDelayed(this, active ? 100 : 250);
            }
        };
        logo.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { v.removeCallbacks(tick); v.post(tick); }
            @Override public void onViewDetachedFromWindow(View v) { v.removeCallbacks(tick); tick.run(); }
        });
        if (logo.isAttachedToWindow()) logo.post(tick);
    }
}
