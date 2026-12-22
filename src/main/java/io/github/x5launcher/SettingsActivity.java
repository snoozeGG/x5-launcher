package io.github.x5launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class SettingsActivity extends Activity {
    private Prefs prefs;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_settings);
        Ui.padForSystemBars(findViewById(R.id.root));
        prefs = new Prefs(this);
        findViewById(R.id.back).setOnClickListener(v -> finish());
        findViewById(R.id.auto_row).setOnClickListener(v -> {
            prefs.setAutoLaunch(!prefs.autoLaunch());
            showValues();
        });
        findViewById(R.id.frontend_row).setOnClickListener(v ->
                startActivity(new Intent(this, FrontendPickerActivity.class)));
        findViewById(R.id.reset_row).setOnClickListener(v -> confirmReset());
        ((TextView) findViewById(R.id.version)).setText(versionName());
    }

    @Override
    protected void onStart() {
        super.onStart();
        showValues();
    }

    private void showValues() {
        ((Switch) findViewById(R.id.auto_switch)).setChecked(prefs.autoLaunch());
        Frontends.App app = Frontends.selected(this);
        ((TextView) findViewById(R.id.frontend_value)).setText(
                app == null ? getString(R.string.none_selected)
                        : app.installed ? app.label
                        : getString(R.string.not_installed, app.label));
    }

    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.reset_title)
                .setMessage(R.string.reset_message)
                .setPositiveButton(R.string.reset, (d, w) -> {
                    prefs.reset();
                    showValues();
                    Toast.makeText(this, R.string.reset_done, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private String versionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "";
        }
    }
}
