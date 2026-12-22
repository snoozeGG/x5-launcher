package io.github.x5launcher;

import android.content.Context;
import android.content.SharedPreferences;

/** Saved choices. They survive closing the app and restarting the phone. */
final class Prefs {
    private static final String AUTO_LAUNCH = "auto_launch";
    private static final String PACKAGE = "frontend_package";
    private static final String LABEL = "frontend_label";

    private final SharedPreferences prefs;

    Prefs(Context context) {
        prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE);
    }

    boolean autoLaunch() {
        return prefs.getBoolean(AUTO_LAUNCH, true);
    }

    void setAutoLaunch(boolean on) {
        prefs.edit().putBoolean(AUTO_LAUNCH, on).apply();
    }

    /** The chosen package, or null if nothing has been chosen yet. */
    String frontendPackage() {
        return prefs.getString(PACKAGE, null);
    }

    /** The chosen app's name, kept so it can still be named after it is uninstalled. */
    String frontendLabel() {
        return prefs.getString(LABEL, frontendPackage());
    }

    void setFrontend(String packageName, String label) {
        prefs.edit().putString(PACKAGE, packageName).putString(LABEL, label).apply();
    }

    void reset() {
        prefs.edit().clear().apply();
    }
}
