package io.github.kevinsalvesen.ktodo;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Paint;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * One list: a field to add items, the open items, then a collapsible
 * Completed section. Ticking an item moves it to Completed; unticking a
 * completed item moves it back. Long-press an item to rename or delete it.
 */
public final class ListActivity extends Activity {

    static final String EXTRA_INDEX = "index";

    private Store.TodoList list;
    private LinearLayout rows;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ArrayList<Store.TodoList> lists = Store.load(this);
        int index = getIntent().getIntExtra(EXTRA_INDEX, -1);
        if (index < 0 || index >= lists.size()) {
            finish();
            return;
        }
        list = lists.get(index);

        int pad = Ui.dp(this, 16);
        EditText input = Ui.textInput(this);
        input.setHint(R.string.add_item);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setOnEditorActionListener((v, actionId, event) -> {
            String text = input.getText().toString().trim();
            if (!text.isEmpty()) {
                list.open.add(0, text);
                Store.save();
                render();
            }
            input.setText("");
            // Keep the keyboard open so several items can be added in a row.
            return true;
        });

        rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(0, 0, 0, Ui.dp(this, 8));
        ScrollView scroll = new ScrollView(this);
        scroll.addView(rows);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(-1, -2);
        inputParams.setMargins(pad, pad / 2, pad, 0);
        content.addView(input, inputParams);
        content.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        Ui.screen(this, list.name, true, content, null);
        render();
    }

    private void render() {
        rows.removeAllViews();
        for (int i = 0; i < list.open.size(); i++) {
            addItem(i, false);
        }
        int done = list.done.size();
        if (done == 0) {
            return;
        }
        TextView header = new TextView(this);
        header.setText(getString(Store.completedCollapsed
                ? R.string.completed_collapsed : R.string.completed_expanded, done));
        header.setTextSize(16);
        TypedValue accent = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.colorAccent, accent, true);
        header.setTextColor(accent.data);
        int pad = Ui.dp(this, 16);
        header.setPadding(pad, pad, pad, pad);
        Ui.makeTappable(header);
        header.setOnClickListener(v -> {
            Store.completedCollapsed = !Store.completedCollapsed;
            render();
        });
        rows.addView(header);
        if (!Store.completedCollapsed) {
            for (int i = 0; i < list.done.size(); i++) {
                addItem(i, true);
            }
        }
    }

    /** Items are identified by their position, so identical texts stay apart. */
    private ArrayList<String> items(boolean done) {
        return done ? list.done : list.open;
    }

    private void addItem(int index, boolean done) {
        String text = items(done).get(index);
        CheckBox box = new CheckBox(this);
        box.setText(text);
        box.setTextSize(18);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setMinHeight(Ui.dp(this, 56));
        int pad = Ui.dp(this, 12);
        box.setPadding(pad, 0, pad, 0);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMarginStart(pad);
        box.setChecked(done);
        if (done) {
            box.setPaintFlags(box.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            box.setTextColor(0xFF80868B);
        }
        box.setOnCheckedChangeListener((v, checked) -> {
            items(done).remove(index);
            items(checked).add(0, text);
            Store.save();
            // Rebuild after the tick has been drawn, not inside its callback.
            rows.post(this::render);
        });
        box.setOnLongClickListener(v -> {
            showItemActions(index, done);
            return true;
        });
        rows.addView(box, params);
    }

    private void showItemActions(int index, boolean done) {
        String text = items(done).get(index);
        new AlertDialog.Builder(this)
                .setTitle(text)
                .setItems(new CharSequence[] {getText(R.string.rename), getText(R.string.delete)},
                        (d, which) -> {
                            if (which == 0) {
                                rename(index, done);
                            } else {
                                confirmDelete(index, done);
                            }
                        })
                .show();
    }

    private void rename(int index, boolean done) {
        Ui.askText(this, R.string.rename_item, items(done).get(index), R.string.rename,
                name -> {
                    items(done).set(index, name);
                    Store.save();
                    render();
                });
    }

    private void confirmDelete(int index, boolean done) {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.delete_item_title, items(done).get(index)))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, which) -> {
                    items(done).remove(index);
                    Store.save();
                    render();
                })
                .show();
    }
}
