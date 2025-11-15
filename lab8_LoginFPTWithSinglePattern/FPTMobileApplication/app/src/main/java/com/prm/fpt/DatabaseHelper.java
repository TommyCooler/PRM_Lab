package com.prm.fpt;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;


public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    private static final String DATABASE_NAME = "fpt_mobile_demo";
    private static final int DATABASE_VERSION = 1;

    // Table Info
    public static final String TABLE_USER = "tbl_user";
    public static final String COLUMN_EMAIL = "email";

    public static final String COLUMN_PASSWORD = "pass";

    public static final String COLUMN_REPASSWORD = "repass";

    // Create Table Query
    private static final String TABLE_CREATE =
            "CREATE TABLE IF NOT EXISTS " + TABLE_USER + " (" +
                    COLUMN_EMAIL + " TEXT PRIMARY KEY, " +
                    COLUMN_PASSWORD + " TEXT, " +
                    COLUMN_REPASSWORD + " TEXT); ";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Called only the first time the database is created
        db.execSQL(TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Called when DATABASE_VERSION increases (e.g., schema changes)
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        onCreate(db);
    }
}
