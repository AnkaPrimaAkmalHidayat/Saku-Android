package id.ankaprima.saku;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.*;
import java.util.ArrayList;

final class Store extends SQLiteOpenHelper {
    Store(Context context) { super(context, "saku.db", null, 1); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE notes (id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "title TEXT NOT NULL, content TEXT NOT NULL, checklist INTEGER NOT NULL," +
            "pinned INTEGER NOT NULL, color INTEGER NOT NULL, updated INTEGER NOT NULL, trashed INTEGER NOT NULL)");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Versi basis data belum didukung");
    }

    private Note read(Cursor cursor) {
        Note n = new Note();
        n.id = cursor.getLong(0);
        n.title = cursor.getString(1);
        n.list = cursor.getInt(3)!=0;
        n.decode(cursor.getString(2));
        n.pinned = cursor.getInt(4)!=0;
        n.color = cursor.getInt(5);
        n.updated = cursor.getLong(6);
        n.trashed = cursor.getInt(7)!=0;
        return n;
    }

    Note get(long id) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT * FROM notes WHERE id=?",
                new String[]{Long.toString(id)})) {
            return c.moveToFirst() ? read(c) : null;
        }
    }

    ArrayList<Note> all(boolean trash) {
        ArrayList<Note> result = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM notes WHERE trashed=? ORDER BY pinned DESC, updated DESC, id DESC",
                new String[]{trash?"1":"0"})) {
            while (c.moveToNext()) result.add(read(c));
        }
        return result;
    }

    void save(Note n) {
        n.updated = System.currentTimeMillis();
        ContentValues v = new ContentValues();
        v.put("title", n.title);
        v.put("content", n.encode());
        v.put("checklist", n.list);
        v.put("pinned", n.pinned);
        v.put("color", n.color);
        v.put("updated", n.updated);
        v.put("trashed", n.trashed);
        SQLiteDatabase db = getWritableDatabase();
        if (n.id==0) n.id = db.insertOrThrow("notes", null, v);
        else if (db.update("notes", v, "id=?", new String[]{Long.toString(n.id)})==0)
            throw new SQLiteException("Catatan sudah dihapus");
    }

    void erase(long id) {
        getWritableDatabase().delete("notes","id=? AND trashed=1",new String[]{Long.toString(id)});
    }
}
