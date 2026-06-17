package com.example.mypersonaldiary;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "diary.db";
    private static final int DATABASE_VERSION = 2; // bumped version

    // ---------- USERS TABLE ----------
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_NAME = "name";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PASSWORD = "password";

    // ---------- DIARY TABLE ----------
    public static final String TABLE_DIARY = "diary";
    public static final String COL_DIARY_ID = "id";
    public static final String COL_DIARY_TITLE = "title";
    public static final String COL_DIARY_CONTENT = "content";
    public static final String COL_DIARY_DATE = "date";
    public static final String COL_DIARY_TIME = "time";
    public static final String COL_DIARY_MOOD = "mood";
    public static final String COL_DIARY_IMAGE = "image"; // path or URI
    public static final String COL_DIARY_USER_ID = "user_id";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // USERS TABLE
        db.execSQL("CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USER_NAME + " TEXT, "
                + COL_USER_EMAIL + " TEXT UNIQUE, "
                + COL_USER_PASSWORD + " TEXT)");

        // DIARY TABLE
        db.execSQL("CREATE TABLE " + TABLE_DIARY + " ("
                + COL_DIARY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_DIARY_TITLE + " TEXT, "
                + COL_DIARY_CONTENT + " TEXT, "
                + COL_DIARY_DATE + " TEXT, "
                + COL_DIARY_TIME + " TEXT, "
                + COL_DIARY_MOOD + " TEXT, "
                + COL_DIARY_IMAGE + " TEXT, "
                + COL_DIARY_USER_ID + " INTEGER, "
                + "FOREIGN KEY(" + COL_DIARY_USER_ID + ") REFERENCES "
                + TABLE_USERS + "(" + COL_USER_ID + "))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DIARY);
        onCreate(db);
    }

    // ================= USERS =================

    public boolean insertUser(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        values.put("password", hashPassword(password));  // store hash
        long result = db.insert("users", null, values);
        return result != -1;
    }

    public boolean validateUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hashed = hashPassword(password); // compare hash
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE email=? AND password=?",
                new String[]{email, hashed});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }


    public Cursor getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COL_USER_EMAIL + "=?",
                new String[]{email});
    }

    public boolean changePassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_PASSWORD, newPassword);
        int rows = db.update(TABLE_USERS, values, COL_USER_EMAIL + "=?",
                new String[]{email});
        return rows > 0;
    }
    // ================= PASSWORD SECURITY =================
    public static String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return password; // fallback (not recommended)
        }
    }

    // ================= DIARY =================

    public boolean addDiaryEntry(String title, String content, String date, String time,
                                 String mood, String imagePath, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DIARY_TITLE, title);
        values.put(COL_DIARY_CONTENT, content);
        values.put(COL_DIARY_DATE, date);
        values.put(COL_DIARY_TIME, time);
        values.put(COL_DIARY_MOOD, mood);
        values.put(COL_DIARY_IMAGE, imagePath);
        values.put(COL_DIARY_USER_ID, userId);
        long result = db.insert(TABLE_DIARY, null, values);
        return result != -1;
    }

    public Cursor getAllDiaryEntries(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM diary WHERE user_id = ? ORDER BY date DESC, time DESC",
                new String[]{String.valueOf(userId)});
    }

    public Cursor getDiaryEntryById(int entryId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_DIARY + " WHERE " + COL_DIARY_ID + "=?",
                new String[]{String.valueOf(entryId)});
    }

    public boolean updateDiaryEntry(int entryId, String title, String content,
                                    String date, String time, String mood, String imagePath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DIARY_TITLE, title);
        values.put(COL_DIARY_CONTENT, content);
        values.put(COL_DIARY_DATE, date);
        values.put(COL_DIARY_TIME, time);
        values.put(COL_DIARY_MOOD, mood);
        values.put(COL_DIARY_IMAGE, imagePath);
        int rows = db.update(TABLE_DIARY, values, COL_DIARY_ID + "=?",
                new String[]{String.valueOf(entryId)});
        return rows > 0;
    }

    public boolean deleteDiaryEntry(int entryId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_DIARY, COL_DIARY_ID + "=?",
                new String[]{String.valueOf(entryId)});
        return rows > 0;
    }

    // ================= EXTRA FEATURES =================

    // Count diary entries for a user
    public int getDiaryCount(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_DIARY +
                        " WHERE " + COL_DIARY_USER_ID + "=?",
                new String[]{String.valueOf(userId)});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
    public boolean checkUserExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE email=?", new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // Search entries by keyword in title or content
    public Cursor searchDiaryEntries(int userId, String keyword) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_DIARY +
                        " WHERE " + COL_DIARY_USER_ID + "=? AND (" +
                        COL_DIARY_TITLE + " LIKE ? OR " +
                        COL_DIARY_CONTENT + " LIKE ?)" +
                        " ORDER BY " + COL_DIARY_ID + " DESC",
                new String[]{String.valueOf(userId), "%" + keyword + "%", "%" + keyword + "%"});
    }
}
