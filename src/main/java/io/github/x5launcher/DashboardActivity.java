package io.github.x5launcher;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

/** The home screen: connection status, automatic launch, chosen frontend. */
public class DashboardActivity extends Activity {
    static final String EXTRA_ERROR = "error";
    private static final long STATUS_INTERVAL_MS = 1000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Prefs prefs;
    private ControllerView controller;
    private TextView status;
    private TextView statusDetail;
    private Switch autoSwitch;

    /** Checks the controller only while this screen is visible. */
    private final Runnable statusCheck = new Runnable() {
        @Override
        public void run() {
            showStatus();
            handler.postDelayed(this, STATUS_INTERVAL_MS);
        }
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_dashboard);
        Ui.padForSystemBars(findViewById(R.id.root));
        prefs = new Prefs(this);
        controller = findViewById(R.id.controller);
        status = findViewById(R.id.status);
        statusDetail = findViewById(R.id.status_detail);
        autoSwitch = findViewById(R.id.auto_switch);

        findViewById(R.id.auto_card).setOnClickListener(v -> {
            prefs.setAutoLaunch(!prefs.autoLaunch());
            showAutoLaunch();
            showStatus();
        });
        findViewById(R.id.frontend_card).setOnClickListener(v ->
                startActivity(new Intent(this, FrontendPickerActivity.class)));
        findViewById(R.id.settings).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
        findViewById(R.id.launch).setOnClickListener(v -> {
            String error = Frontends.launch(this);
            if (error != null) Ui.showLaunchError(this, error);
        });
        if (state == null) showErrorFrom(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        showErrorFrom(intent);
    }

    @Override
    protected void onStart() {
        super.onStart();
        showAutoLaunch();
        showFrontend();
        statusCheck.run();
    }

    @Override
    protected void onStop() {
        handler.removeCallbacks(statusCheck);
        super.onStop();
    }

    private void showErrorFrom(Intent intent) {
        String error = intent.getStringExtra(EXTRA_ERROR);
        if (error != null) Ui.showLaunchError(this, error);
    }

    private void showStatus() {
        boolean connected = Controller.isConnected(this);
        controller.setConnected(connected);
        status.setText(connected ? R.string.connected : R.string.disconnected);
        status.setTextColor(getColor(connected ? R.color.good : R.color.text));
        statusDetail.setText(connected ? R.string.connected_detail
                : prefs.autoLaunch() ? R.string.disconnected_auto : R.string.disconnected_manual);
    }

    private void showAutoLaunch() {
        boolean on = prefs.autoLaunch();
        autoSwitch.setChecked(on);
        ((TextView) findViewById(R.id.auto_detail)).setText(on ? R.string.auto_on : R.string.auto_off);
    }

    private void showFrontend() {
        Frontends.App app = Frontends.selected(this);
        TextView name = findViewById(R.id.frontend_name);
        TextView detail = findViewById(R.id.frontend_detail);
        ImageView icon = findViewById(R.id.frontend_icon);
        Button launch = findViewById(R.id.launch);
        boolean ready = app != null && app.installed;

        name.setText(app == null ? getString(R.string.none_selected) : app.label);
        detail.setText(app == null ? R.string.none_detail
                : ready ? R.string.frontend_detail : R.string.missing_detail);
        detail.setTextColor(getColor(app != null && !ready ? R.color.bad : R.color.text_muted));
        if (ready) icon.setImageDrawable(app.icon);
        else icon.setImageResource(R.drawable.ic_apps);
        controller.setScreenIcon(ready ? app.icon : null);
        launch.setText(ready ? getString(R.string.launch_named, app.label)
                : getString(R.string.launch));
    }
}
