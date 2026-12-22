package io.github.x5launcher;

import android.app.Activity;
import android.content.Intent;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Bundle;

/** Android starts this when the controller is plugged in. It opens the chosen frontend and closes. */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        UsbDevice device = getIntent().getParcelableExtra(UsbManager.EXTRA_DEVICE);
        if (device == null) {
            // Not a plug-in, for example an old home screen shortcut.
            startActivity(new Intent(this, DashboardActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } else if (Controller.matches(device) && new Prefs(this).autoLaunch()) {
            launchFrontend();
        }
        finish();
    }

    private void launchFrontend() {
        String error = Frontends.launch(this);
        if (error != null) {
            startActivity(new Intent(this, DashboardActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    .putExtra(DashboardActivity.EXTRA_ERROR, error));
        }
    }
}
