package id.ankaprima.saku;

import java.util.ArrayList;
import java.util.Locale;

final class Note {
    static final class Item {
        String text;
        boolean done;
        Item(String text, boolean done) { this.text = text; this.done = done; }
    }

    long id, updated;
    int color;
    boolean list, pinned, trashed;
    String title = "", body = "";
    final ArrayList<Item> items = new ArrayList<>();

    // Each checklist row is a single line with a leading completion flag.
    String encode() {
        if (!list) return body;
        StringBuilder out = new StringBuilder();
        for (Item item : items) {
            String text = item.text.replace('\n', ' ').replace('\r',' ');
            if (text.trim().isEmpty()) continue;
            if (out.length() > 0) out.append('\n');
            out.append(item.done ? '1' : '0').append(text);
        }
        return out.toString();
    }

    void decode(String value) {
        items.clear();
        if (!list) { body = value; return; }
        for (String line : value.split("\n"))
            if (!line.isEmpty()) items.add(new Item(line.substring(1), line.charAt(0)=='1'));
    }

    boolean empty() { return title.trim().isEmpty() && encode().trim().isEmpty(); }

    String label() {
        if (!title.trim().isEmpty()) return title.trim();
        if (list) return "Daftar centang";
        String trimmed = body.trim();
        int end = trimmed.indexOf('\n');
        return end < 0 ? trimmed : trimmed.substring(0,end);
    }

    String preview() {
        String trimmed = body.trim();
        if (!title.trim().isEmpty()) return trimmed;
        int end = trimmed.indexOf('\n');
        return end < 0 ? "" : trimmed.substring(end+1).trim();
    }

    String shareText() {
        StringBuilder out = new StringBuilder(title.trim());
        if (list) {
            for (Item item : items) {
                if (item.text.trim().isEmpty()) continue;
                if (out.length()>0) out.append('\n');
                out.append(item.done ? "☑ " : "☐ ").append(item.text);
            }
        } else {
            if (out.length()>0 && !body.trim().isEmpty()) out.append("\n\n");
            out.append(body.trim());
        }
        return out.toString();
    }

    boolean matches(String query) {
        return query.trim().isEmpty() ||
            shareText().toLowerCase(Locale.ROOT).contains(query.trim().toLowerCase(Locale.ROOT));
    }
}
