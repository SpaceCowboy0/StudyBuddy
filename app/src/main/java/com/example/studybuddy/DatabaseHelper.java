package com.example.studybuddy;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "studybuddy.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_SESSIONS = "sessions";
    public static final String COL_ID = "id";
    public static final String COL_SUBJECT = "subject";
    public static final String COL_DATE = "date";
    public static final String COL_TIME = "time";
    public static final String COL_LOCATION = "location";
    public static final String COL_JOINED = "joined";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_SESSIONS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SUBJECT + " TEXT NOT NULL, "
                + COL_DATE + " TEXT NOT NULL, "
                + COL_TIME + " TEXT NOT NULL, "
                + COL_LOCATION + " TEXT NOT NULL, "
                + COL_JOINED + " INTEGER DEFAULT 0)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SESSIONS);
        onCreate(db);
    }

    public long addSession(StudySession session) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SUBJECT, session.getSubject());
        values.put(COL_DATE, session.getDate());
        values.put(COL_TIME, session.getTime());
        values.put(COL_LOCATION, session.getLocation());
        values.put(COL_JOINED, session.isJoined() ? 1 : 0);
        return db.insert(TABLE_SESSIONS, null, values);
    }

    public List<StudySession> getSessions(String keyword) {
        List<StudySession> sessions = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String selection = null;
        String[] args = null;
        if (keyword != null && !keyword.isEmpty()) {
            selection = COL_SUBJECT + " LIKE ? OR " + COL_DATE + " LIKE ?";
            String like = "%" + keyword + "%";
            args = new String[]{like, like};
        }

        try (Cursor c = db.query(TABLE_SESSIONS, null, selection, args, null, null,
                COL_DATE + " ASC, " + COL_TIME + " ASC")) {
            while (c.moveToNext()) {
                sessions.add(new StudySession(
                        c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_SUBJECT)),
                        c.getString(c.getColumnIndexOrThrow(COL_DATE)),
                        c.getString(c.getColumnIndexOrThrow(COL_TIME)),
                        c.getString(c.getColumnIndexOrThrow(COL_LOCATION)),
                        c.getInt(c.getColumnIndexOrThrow(COL_JOINED)) == 1));
            }
        }
        return sessions;
    }

    public void setJoined(int id, boolean joined) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_JOINED, joined ? 1 : 0);
        db.update(TABLE_SESSIONS, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void deleteSession(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_SESSIONS, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }
}
