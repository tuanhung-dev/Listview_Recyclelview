package com.example.subjectlistviewapp;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.Cursor;
import android.content.ContentValues;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "SubjectManager.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_SUBJECT = "subjects";

    public static final String COL_SUBJECT_ID = "id";
    public static final String COL_SUBJECT_NAME = "name";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createSubjectTable = "CREATE TABLE " + TABLE_SUBJECT + " (" +
                COL_SUBJECT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_SUBJECT_NAME + " TEXT NOT NULL UNIQUE)";
        db.execSQL(createSubjectTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SUBJECT);
        onCreate(db);
    }

    public boolean addSubject(String subjectName) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_SUBJECT_NAME, subjectName);

        long result = db.insert(TABLE_SUBJECT, null, values);
        db.close();

        return result != -1;
    }

    public Cursor getAllSubjects() {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_SUBJECT + " ORDER BY " + COL_SUBJECT_ID + " DESC",
                null
        );
    }

    public boolean deleteSubject(int subjectId) {
        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_SUBJECT,
                COL_SUBJECT_ID + "=?",
                new String[]{String.valueOf(subjectId)}
        );

        db.close();

        return result > 0;
    }

    public void deleteAllSubjects() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SUBJECT, null, null);
        db.close();
    }
}