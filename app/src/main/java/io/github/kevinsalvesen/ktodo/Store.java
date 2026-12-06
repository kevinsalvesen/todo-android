package io.github.kevinsalvesen.ktodo;

import android.content.Context;
import android.util.AtomicFile;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;

/**
 * All lists, kept in memory and saved to one small private file after every
 * change. The file is a plain binary dump (counts plus UTF-8 strings) written
 * through {@link AtomicFile}, so a crash mid-write never loses the old data.
 */
final class Store {

    static final class TodoList {
        String name;
        final ArrayList<String> open = new ArrayList<>();
        final ArrayList<String> done = new ArrayList<>();

        TodoList(String name) {
            this.name = name;
        }
    }

    private static final int FORMAT = 1;

    static ArrayList<TodoList> lists;
    /** Whether the Completed section is folded; remembered while the app runs. */
    static boolean completedCollapsed;
    private static AtomicFile file;

    private Store() {
    }

    static ArrayList<TodoList> load(Context context) {
        if (lists != null) {
            return lists;
        }
        lists = new ArrayList<>();
        file = new AtomicFile(new File(context.getFilesDir(), "lists"));
        try (DataInputStream in = new DataInputStream(file.openRead())) {
            if (in.readInt() == FORMAT) {
                for (int n = in.readInt(); n > 0; n--) {
                    TodoList list = new TodoList(in.readUTF());
                    readStrings(in, list.open);
                    readStrings(in, list.done);
                    lists.add(list);
                }
            }
        } catch (IOException e) {
            // No file yet (first start) or unreadable: start empty.
        }
        return lists;
    }

    static void save() {
        FileOutputStream stream = null;
        try {
            stream = file.startWrite();
            DataOutputStream out = new DataOutputStream(stream);
            out.writeInt(FORMAT);
            out.writeInt(lists.size());
            for (TodoList list : lists) {
                out.writeUTF(list.name);
                writeStrings(out, list.open);
                writeStrings(out, list.done);
            }
            out.flush();
            file.finishWrite(stream);
        } catch (IOException e) {
            if (stream != null) {
                file.failWrite(stream);
            }
        }
    }

    private static void readStrings(DataInputStream in, ArrayList<String> into)
            throws IOException {
        for (int n = in.readInt(); n > 0; n--) {
            into.add(in.readUTF());
        }
    }

    private static void writeStrings(DataOutputStream out, ArrayList<String> items)
            throws IOException {
        out.writeInt(items.size());
        for (String item : items) {
            out.writeUTF(item);
        }
    }
}
