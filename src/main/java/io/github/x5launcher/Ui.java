package io.github.x5launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Insets;
import android.os.Build;
import android.view.View;
import android.view.WindowInsets;

/** Small helpers shared by the screens. */
final class Ui {
    private Ui() {}

    /** Keeps content clear of the status bar, navigation bar and camera cutout. */
    static void padForSystemBars(View root) {
        int left = root.getPaddingLeft(), top = root.getPaddingTop();
        int right = root.getPaddingRight(), bottom = root.getPaddingBottom();
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                view.setPadding(left + bars.left, top + bars.top,
                        right + bars.right, bottom + bars.bottom);
            } else {
                view.setPadding(left + insets.getSystemWindowInsetLeft(),
                        top + insets.getSystemWindowInsetTop(),
                        right + insets.getSystemWindowInsetRight(),
                        bottom + insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
    }

    static void showLaunchError(Activity activity, String message) {
        new AlertDialog.Builder(activity)
                .setTitle(R.string.error_title)
                .setMessage(message)
                .setPositiveButton(R.string.choose_frontend, (d, w) ->
                        activity.startActivity(new android.content.Intent(
                                activity, FrontendPickerActivity.class)))
                .setNegativeButton(R.string.close, null)
                .show();
    }
}
