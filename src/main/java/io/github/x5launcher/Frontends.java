package io.github.x5launcher;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Finds installed frontends and opens the chosen one. */
final class Frontends {

    static final class App {
        final String packageName;
        final String label;
        final Drawable icon;
        /** False when a saved choice has since been uninstalled or disabled. */
        final boolean installed;

        App(String packageName, String label, Drawable icon, boolean installed) {
            this.packageName = packageName;
            this.label = label;
            this.icon = icon;
            this.installed = installed;
        }
    }

    /** Known frontends. The order decides which one is used before the user picks. */
    private static final List<String> KNOWN = Arrays.asList(
            "org.es_de.frontend",
            "com.magneticchen.daijishou",
            "com.radikal.gamelauncher",      // Beacon
            "org.pegasus_frontend.android",
            "rip.moth.cocoonshell",          // Cocoon
            "com.iisulauncher",              // iiSU
            "com.neogamelab.neostation",
            "com.nendo.argosy",
            "com.k2.consolelauncher",
            "com.retrohrai.launcher",
            "com.ruby.wavelauncher",
            "com.zneko.launcher",
            "fyi.slot.konkr",
            "dev.cannoli.scorza");

    /** Catches builds of the same frontends that use another package name. */
    private static final String[] NAMES = {
            "es-de", "daijish", "beacon game", "beacon launcher", "pegasus", "cocoon", "neostation"};

    /** Real apps whose names also match NAMES. */
    private static final Set<String> NOT_FRONTENDS = new HashSet<>(Arrays.asList(
            "com.esde.companion", "com.quantumsoul.esde_android"));

    private Frontends() {}

    static boolean isFrontend(App app) {
        if (KNOWN.contains(app.packageName)) return true;
        if (NOT_FRONTENDS.contains(app.packageName)) return false;
        String label = app.label.toLowerCase(Locale.ROOT);
        for (String name : NAMES) {
            if (label.startsWith(name)) return true;
        }
        return false;
    }

    /** Every app that can be opened, sorted by name. Slow enough to keep off the main thread. */
    static List<App> allApps(Context context) {
        PackageManager pm = context.getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<App> apps = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        seen.add(context.getPackageName());
        for (ResolveInfo info : pm.queryIntentActivities(query, 0)) {
            String packageName = info.activityInfo.packageName;
            if (seen.add(packageName)) {
                apps.add(new App(packageName, info.loadLabel(pm).toString(), info.loadIcon(pm), true));
            }
        }
        apps.sort((a, b) -> a.label.compareToIgnoreCase(b.label));
        return apps;
    }

    /** The user's choice, or the first known frontend if they have not chosen. Null if there is none. */
    static App selected(Context context) {
        Prefs prefs = new Prefs(context);
        String chosen = prefs.frontendPackage();
        if (chosen != null) {
            App app = find(context, chosen);
            return app != null ? app : new App(chosen, prefs.frontendLabel(), null, false);
        }
        for (String packageName : KNOWN) {
            App app = find(context, packageName);
            if (app != null) return app;
        }
        for (App app : allApps(context)) {
            if (isFrontend(app)) return app;
        }
        return null;
    }

    private static App find(Context context, String packageName) {
        PackageManager pm = context.getPackageManager();
        Intent launch = pm.getLaunchIntentForPackage(packageName);
        ResolveInfo info = launch == null ? null : pm.resolveActivity(launch, 0);
        if (info == null) return null;
        return new App(packageName, info.loadLabel(pm).toString(), info.loadIcon(pm), true);
    }

    /** Opens the selected frontend. Returns null if it worked, or a message to show the user. */
    static String launch(Context context) {
        App app = selected(context);
        if (app == null) return context.getString(R.string.error_none);
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(app.packageName);
        if (launch == null) return context.getString(R.string.error_missing, app.label);
        try {
            context.startActivity(launch);
            return null;
        } catch (ActivityNotFoundException | SecurityException e) {
            return context.getString(R.string.error_failed, app.label);
        }
    }
}
