package io.github.kevinsalvesen.ktodo;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.os.Build;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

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
     * A colour from the current theme, for example
     * {@code android.R.attr.textColorSecondary}. The theme is light or dark
     * to match the device, so colours read this way suit both.
     */
    static int themeColor(Activity activity, int attr) {
        TypedValue value = new TypedValue();
        activity.getTheme().resolveAttribute(attr, value, true);
        return value.resourceId != 0
                ? activity.getColorStateList(value.resourceId).getDefaultColor()
                : value.data;
    }

    /**
     * Builds a screen: a coloured title bar, then {@code content} filling the
     * rest. The app draws its own title bar instead of using the framework
     * action bar, so it alone decides where content starts. From Android 15
     * apps are drawn edge to edge, behind the status bar, navigation bar and
     * keyboard; the paddings below keep everything clear of them.
     *
     * @param back   adds a back arrow that closes the screen
     * @param action optional text button at the right end of the bar
     */
    static LinearLayout screen(Activity activity, CharSequence title, boolean back,
            View content, TextView action) {
        // Teal, darker in dark mode (res/values-night/colors.xml).
        int barColor = activity.getColor(R.color.bar);
        LinearLayout bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(barColor);
        int pad = dp(activity, 16);
        bar.setMinimumHeight(dp(activity, 64));
        bar.setPadding(back ? 0 : pad, 0, action == null ? pad : 0, 0);

        if (back) {
            TextView arrow = barButton(activity, "\u2190");
            arrow.setTextSize(24);
            arrow.setContentDescription(activity.getText(R.string.back));
            arrow.setOnClickListener(v -> activity.finish());
            bar.addView(arrow);
        }
        TextView name = new TextView(activity);
        name.setText(title);
        name.setTextSize(22);
        name.setTextColor(Color.WHITE);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        bar.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
        if (action != null) {
            bar.addView(action);
        }

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.addView(bar, new LinearLayout.LayoutParams(-1, -2));
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1));

        Window window = activity.getWindow();
        window.setStatusBarColor(barColor);
        if (Build.VERSION.SDK_INT >= 35) {
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
                // The bar's colour runs up behind the status bar.
                bar.setPadding(bar.getPaddingLeft(), bars.top, bar.getPaddingRight(), 0);
                view.setPadding(bars.left, 0, bars.right, bars.bottom);
                return insets;
            });
        }
        activity.setContentView(root);
        return root;
    }

    /** A tappable white text button for the title bar. */
    static TextView barButton(Activity activity, CharSequence text) {
        TextView button = new TextView(activity);
        button.setText(text);
        button.setTextSize(16);
        button.setTextColor(Color.WHITE);
        button.setGravity(Gravity.CENTER);
        int pad = dp(activity, 16);
        button.setPadding(pad, 0, pad, 0);
        button.setMinimumWidth(dp(activity, 56));
        button.setMinimumHeight(dp(activity, 56));
        TypedValue value = new TypedValue();
        activity.getTheme().resolveAttribute(
                android.R.attr.selectableItemBackgroundBorderless, value, true);
        button.setBackgroundResource(value.resourceId);
        return button;
    }

    /**
     * A single-line text box whose keyboard starts each entry with a capital
     * letter, as for a sentence.
     */
    static EditText textInput(Activity activity) {
        EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT);
        input.setSingleLine(true);
        return input;
    }

    /** Asks for one line of text, for example a list name. */
    static void askText(Activity activity, int title, String initial, int action,
            TextCallback callback) {
        EditText input = textInput(activity);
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
