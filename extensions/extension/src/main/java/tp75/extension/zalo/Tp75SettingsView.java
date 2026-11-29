/* SPDX-License-Identifier: GPL-3.0-only
 * Placeholder-superclass pattern adapted from Zeldris v1.14.0.
 * ABI checked against signed Zalo 26.11.01 classes5.dex. See THIRD-PARTY-NOTICES.md.
 */
package tp75.extension.zalo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;

/** The patch changes this class to extend Zalo BaseSettingView before APK output. */
public class Tp75SettingsView {
    public Tp75SettingsView() { }
    public Object[] Q6() { return new Object[0]; }
    public int R6() { return 0; }
    public void P6() { }
    public void T6() { }
    public void X6() { }
    public View V6(LayoutInflater inflater, LinearLayout parent, Bundle state) {
        return Tp75SettingsPage.build(parent);
    }
    public void H5(View view, Bundle state) {
        // The patch prepends invoke-super BaseSettingView.H5, retaining its lifecycle/inset setup.
        Tp75SettingsPage.onReady(view);
    }
    public String getTrackingKey() { return "TP75Settings"; }
}
