package io.github.kevinsalvesen.ktodo;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * Start screen: all lists with their number of open items. Tap a list to open
 * it, long-press it to rename or delete it. "New list" in the title bar adds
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
        scroll.addView(rows);

        TextView newList = Ui.barButton(this, getText(R.string.new_list));
        newList.setOnClickListener(v -> askNewList());
        Ui.screen(this, getText(R.string.app_name), false, scroll, newList);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Item counts may have changed in the list screen.
        render();
    }

    private void askNewList() {
        Ui.askText(this, R.string.new_list, "", R.string.create, name -> {
            lists.add(new Store.TodoList(name));
            Store.save();
            open(lists.size() - 1);
        });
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
            name.setTextColor(Ui.themeColor(this, android.R.attr.textColorPrimary));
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
