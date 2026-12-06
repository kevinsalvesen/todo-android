package io.github.kevinsalvesen.todo;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * Start screen: all lists with their number of open items. Tap a list to open
 * it, long-press it to rename or delete it, "New list" in the action bar adds
 * one. Views are built in code rather than inflated from XML layouts, which
 * keeps the APK (Android Package) small and startup fast.
 */
public final class MainActivity extends Activity {

    private ArrayList<Store.TodoList> lists;
    private LinearLayout rows;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        lists = Store.load(this);

        rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        scroll.addView(rows);
        Ui.avoidSystemBars(scroll);
        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Item counts may have changed in the list screen.
        render();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(R.string.new_list)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS | MenuItem.SHOW_AS_ACTION_WITH_TEXT);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        Ui.askText(this, R.string.new_list, "", R.string.create, name -> {
            lists.add(new Store.TodoList(name));
            Store.save();
            open(lists.size() - 1);
        });
        return true;
    }

    private void render() {
        rows.removeAllViews();
        if (lists.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(R.string.no_lists);
            empty.setTextSize(16);
            empty.setGravity(Gravity.CENTER);
            int pad = Ui.dp(this, 32);
            empty.setPadding(pad, pad, pad, pad);
            rows.addView(empty);
            return;
        }
        int padH = Ui.dp(this, 20);
        int padV = Ui.dp(this, 16);
        for (int i = 0; i < lists.size(); i++) {
            Store.TodoList list = lists.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(padH, padV, padH, padV);
            Ui.makeTappable(row);

            TextView name = new TextView(this);
            name.setText(list.name);
            name.setTextSize(18);
            name.setTextColor(0xFF202124);
            row.addView(name, new LinearLayout.LayoutParams(0, -2, 1));

            TextView count = new TextView(this);
            int open = list.open.size();
            count.setText(open == 0 ? "" : String.valueOf(open));
            count.setTextSize(16);
            row.addView(count);

            int index = i;
            row.setOnClickListener(v -> open(index));
            row.setOnLongClickListener(v -> {
                showListActions(index);
                return true;
            });
            rows.addView(row);
        }
    }

    private void open(int index) {
        startActivity(new Intent(this, ListActivity.class)
                .putExtra(ListActivity.EXTRA_INDEX, index));
    }

    private void showListActions(int index) {
        Store.TodoList list = lists.get(index);
        new AlertDialog.Builder(this)
                .setTitle(list.name)
                .setItems(new CharSequence[] {getText(R.string.rename), getText(R.string.delete)},
                        (d, which) -> {
                            if (which == 0) {
                                rename(list);
                            } else {
                                confirmDelete(list);
                            }
                        })
                .show();
    }

    private void rename(Store.TodoList list) {
        Ui.askText(this, R.string.rename_list, list.name, R.string.rename, name -> {
            list.name = name;
            Store.save();
            render();
        });
    }

    private void confirmDelete(Store.TodoList list) {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.delete_list_title, list.name))
                .setMessage(R.string.delete_list_message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, which) -> {
                    lists.remove(list);
                    Store.save();
                    render();
                })
                .show();
    }
}
