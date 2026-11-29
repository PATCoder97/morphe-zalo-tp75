/* SPDX-License-Identifier: GPL-3.0-only
 * Logo lifecycle/effect adapted from Zensetting zen.19. Timer placement adapted
 * from Nezumi v1.8.1 CallRecordingUi.placeLabel/release; see THIRD-PARTY-NOTICES.md.
 */
package tp75.extension.zalo.call;

import android.graphics.ColorFilter;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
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
        label.setId(View.generateViewId());
        label.setTextColor(0xFFFF3B30);
        label.setTextSize(13);
        label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        label.setGravity(Gravity.CENTER);
        label.setSingleLine(true);
        label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

        Runnable tick = new Runnable() {
            private boolean active;
            private ColorFilter original;
            private void restore() {
                if (!active) return;
                logo.getOverlay().remove(glow);
                releaseLabel(label);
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
                    // REC belongs beneath the visible call timer, never below the HD/logo area.
                    placeLabel(root, label);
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

    private static View byName(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    private static void repoint(RelativeLayout parent, int from, int to, View except) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child == except || !(child.getLayoutParams() instanceof RelativeLayout.LayoutParams)) continue;
            RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) child.getLayoutParams();
            if (params.getRule(RelativeLayout.BELOW) == from) {
                params.addRule(RelativeLayout.BELOW, to);
                child.setLayoutParams(params);
            }
        }
    }

    private static void releaseLabel(TextView label) {
        if (!(label.getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) label.getParent();
        if (parent instanceof RelativeLayout && label.getTag() instanceof Integer) {
            repoint((RelativeLayout) parent, label.getId(), (Integer) label.getTag(), label);
        }
        parent.removeView(label);
        label.setTag(null);
    }

    private static void placeLabel(View root, TextView label) {
        View video = byName(root, "call_vidElapsedTime");
        View audio = byName(root, "call_audio_elapsed_time");
        View timer = video != null && video.isShown() ? video
            : audio != null && audio.isShown() ? audio : null;
        int gap = Math.round(2 * root.getResources().getDisplayMetrics().density);
        if (timer == video && timer != null && timer.getParent() instanceof LinearLayout
                && ((LinearLayout) timer.getParent()).getOrientation() == LinearLayout.VERTICAL) {
            LinearLayout parent = (LinearLayout) timer.getParent();
            int wanted = parent.indexOfChild(timer) + 1;
            if (label.getParent() != parent || parent.indexOfChild(label) != wanted) {
                releaseLabel(label);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
                params.gravity = Gravity.CENTER_HORIZONTAL;
                params.topMargin = gap;
                parent.addView(label, Math.min(wanted, parent.getChildCount()), params);
            }
            label.setVisibility(View.VISIBLE);
            return;
        }
        View switcher = byName(root, "call_switcherInCallStatus");
        if (timer == audio && timer != null && switcher != null && switcher.isShown()
                && switcher.getId() != View.NO_ID && switcher.getParent() instanceof RelativeLayout) {
            RelativeLayout parent = (RelativeLayout) switcher.getParent();
            if (label.getParent() != parent) {
                releaseLabel(label);
                RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(-2, -2);
                params.addRule(RelativeLayout.CENTER_HORIZONTAL);
                params.addRule(RelativeLayout.BELOW, switcher.getId());
                params.topMargin = gap;
                label.setTag(switcher.getId());
                parent.addView(label, params);
            }
            label.setVisibility(View.VISIBLE);
            // Move content that followed the timer below REC, and restore it on stop/detach.
            repoint(parent, switcher.getId(), label.getId(), label);
            return;
        }
        // No supported timer is visible (ringing/minimised/rebuilt): never fall back near HD.
        releaseLabel(label);
    }

}
