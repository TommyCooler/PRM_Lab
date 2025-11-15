package com.example.fptlogin;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "FPT_Database.db";
    public static final int DB_VERSION = 1;

    public static final String TBL_USER = "Tbl_user";
    public static final String COL_EMAIL = "Email";
    public static final String COL_PASS  = "pass";
    public static final String COL_REPASS = "repass";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TBL_USER + " (" +
                COL_EMAIL + " TEXT PRIMARY KEY, " +
                COL_PASS  + " TEXT, " +
                COL_REPASS + " TEXT)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TBL_USER);
        onCreate(db);
    }

    public boolean insertUser(String email, String pass, String repass) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_EMAIL, email.trim());
        v.put(COL_PASS, pass);
        v.put(COL_REPASS, repass);
        // Không ném exception khi trùng khóa chính
        long id = db.insertWithOnConflict(TBL_USER, null, v, SQLiteDatabase.CONFLICT_IGNORE);
        return id != -1L;
    }

    public boolean isEmailExists(String email) {
        String sql = "SELECT 1 FROM " + TBL_USER + " WHERE " + COL_EMAIL + "=? LIMIT 1";
        try (Cursor c = getReadableDatabase().rawQuery(sql, new String[]{email.trim()})) {
            return c.moveToFirst();
        }
    }

    public boolean isLoginValid(String email, String pass) {
        String sql = "SELECT 1 FROM " + TBL_USER + " WHERE " + COL_EMAIL + "=? AND " + COL_PASS + "=? LIMIT 1";
        try (Cursor c = getReadableDatabase().rawQuery(sql, new String[]{email.trim(), pass})) {
            return c.moveToFirst();
        }
    }
}
