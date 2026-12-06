package io.github.kevinsalvesen.todo;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;

/**
 * Entry screen. Views are built in code rather than inflated from XML
 * layouts, which keeps the APK (Android Package) small and startup fast.
 */
public final class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView text = new TextView(this);
        text.setText(R.string.empty_list);
        text.setTextSize(18);
        text.setGravity(Gravity.CENTER);
        setContentView(text);
    }
}
