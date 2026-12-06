package io.github.kevinsalvesen.todo;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Insets;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;

/** Small view helpers shared by both screens. */
final class Ui {

    interface TextCallback {
        void onText(String text);
    }

    private Ui() {
    }

    static int dp(Activity activity, float dp) {
        return Math.round(dp * activity.getResources().getDisplayMetrics().density);
    }

    /** Gives a row the theme's ripple so taps are visible. */
    static void makeTappable(View view) {
        TypedValue value = new TypedValue();
        view.getContext().getTheme()
                .resolveAttribute(android.R.attr.selectableItemBackground, value, true);
        view.setBackgroundResource(value.resourceId);
    }

    /**
     * From Android 15 apps are drawn edge to edge: keep the content clear of
     * the navigation bar and the on-screen keyboard.
     */
    static void avoidSystemBars(View root) {
        if (Build.VERSION.SDK_INT < 35) {
            return;
        }
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
            view.setPadding(bars.left, 0, bars.right, bars.bottom);
            return insets;
        });
    }

    /** Asks for one line of text, for example a list name. */
    static void askText(Activity activity, int title, String initial, int action,
            TextCallback callback) {
        EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setText(initial);
        input.setSelection(input.length());
        FrameLayout frame = new FrameLayout(activity);
        int pad = dp(activity, 20);
        frame.setPadding(pad, dp(activity, 8), pad, 0);
        frame.addView(input);

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(title)
                .setView(frame)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(action, (d, which) -> {
                    String text = input.getText().toString().trim();
                    if (!text.isEmpty()) {
                        callback.onText(text);
                    }
                })
                .create();
        dialog.getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        dialog.show();
        input.requestFocus();
    }
}
