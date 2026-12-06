package com.pinkverse.ai;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import java.util.*;

public class LocalStore extends SQLiteOpenHelper {
    public LocalStore(Context c) { super(c, "pinkverse.db", null, 1); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE characters(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, age INTEGER NOT NULL, gender TEXT, description TEXT)");
        db.execSQL("CREATE TABLE messages(id INTEGER PRIMARY KEY AUTOINCREMENT, character_id INTEGER NOT NULL, role TEXT NOT NULL, body TEXT NOT NULL, created_at INTEGER NOT NULL)");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldV, int newV) { }

    public long addCharacter(String name, int age, String gender, String description) {
        ContentValues v = new ContentValues();
        v.put("name", name); v.put("age", age); v.put("gender", gender); v.put("description", description);
        return getWritableDatabase().insert("characters", null, v);
    }

    public void updateCharacter(long id, String name, int age, String gender, String description) {
        ContentValues v = new ContentValues();
        v.put("name", name); v.put("age", age); v.put("gender", gender); v.put("description", description);
        getWritableDatabase().update("characters", v, "id=?", new String[]{String.valueOf(id)});
    }

    public void deleteCharacter(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("messages", "character_id=?", new String[]{String.valueOf(id)});
        db.delete("characters", "id=?", new String[]{String.valueOf(id)});
    }

    public List<CharacterItem> getCharacters() {
        List<CharacterItem> out = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery("SELECT id,name,age,gender,description FROM characters ORDER BY id DESC", null)) {
            while (c.moveToNext()) out.add(new CharacterItem(c.getLong(0), c.getString(1), c.getInt(2), c.getString(3), c.getString(4)));
        }
        return out;
    }

    public void addMessage(long characterId, String role, String body) {
        ContentValues v = new ContentValues();
        v.put("character_id", characterId); v.put("role", role); v.put("body", body); v.put("created_at", System.currentTimeMillis());
        getWritableDatabase().insert("messages", null, v);
    }

    public List<ChatMessage> getMessages(long characterId) {
        List<ChatMessage> out = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT role,body FROM messages WHERE character_id=? ORDER BY id ASC",
                new String[]{String.valueOf(characterId)})) {
            while (c.moveToNext()) out.add(new ChatMessage(c.getString(0), c.getString(1)));
        }
        return out;
    }

    public static class CharacterItem {
        public final long id; public final String name, gender, description; public final int age;
        public CharacterItem(long i, String n, int a, String g, String d) { id=i; name=n; age=a; gender=g; description=d; }
    }
    public static class ChatMessage {
        public final String role, body;
        public ChatMessage(String r, String b) { role=r; body=b; }
    }
}
