package io.github.x5launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Bundle;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String CONTROLLER = "GameSir-X5 Lite";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        UsbDevice device = getIntent().getParcelableExtra(UsbManager.EXTRA_DEVICE);
        // No device means the app icon was tapped.
        if (device == null || CONTROLLER.equals(device.getProductName())) openEsDe();
        finish();
    }

    private void openEsDe() {
        PackageManager pm = getPackageManager();
        Intent launch = pm.getLaunchIntentForPackage("org.es_de.frontend");
        if (launch == null) {
            // Fall back to finding ES-DE by its name.
            Intent all = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            for (ResolveInfo app : pm.queryIntentActivities(all, 0)) {
                if (app.loadLabel(pm).toString().startsWith("ES-DE")) {
                    launch = pm.getLaunchIntentForPackage(app.activityInfo.packageName);
                    break;
                }
            }
        }
        if (launch != null) startActivity(launch);
        else Toast.makeText(this, "ES-DE not found", Toast.LENGTH_LONG).show();
    }
}
