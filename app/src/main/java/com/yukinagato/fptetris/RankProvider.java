package com.yukinagato.fptetris;


import android.content.ContentProvider;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;
import android.content.Context;
import android.content.ContentValues;
import android.content.ContentUris;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

public class RankProvider extends ContentProvider
{
    public static final String AUTHORITY = "com.yukinagato.fptetris.tetrisrankprovider";
    public static final Uri CONTENT_URI =
            Uri.parse("content://" + AUTHORITY + "/rank");

    private SQLiteDatabase db;

    private static class DBHelper extends SQLiteOpenHelper {
        public DBHelper(Context context) {
            super(context, "rank.db", null, 1);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE rank (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "num INTEGER, " +
                    "name TEXT, " +
                    "score INTEGER)");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS rank");
            onCreate(db);
        }
    }

    @Override
    public boolean onCreate() {
        DBHelper helper = new DBHelper(getContext());
        db = helper.getWritableDatabase();
        return true;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        long id = db.insert("rank", null, values);
        db.execSQL("UPDATE rank SET num = (SELECT COUNT(*) FROM rank r2 WHERE r2.score >= rank.score)");
        return ContentUris.withAppendedId(CONTENT_URI, id);
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String s, @Nullable String[] strings) {
        return db.delete("rank", s, strings);
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues contentValues, @Nullable String s, @Nullable String[] strings) {
        return db.update("rank", contentValues, s, strings);
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        return db.query("rank", projection, selection,
                selectionArgs, null, null, sortOrder);
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return null;
    }
}
