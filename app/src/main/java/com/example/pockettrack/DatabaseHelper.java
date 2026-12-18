package com.example.pockettrack;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * The only class that talks to SQLite. The UI never writes SQL; it calls these methods.
 *
 * Table expenses(id, amount, category, note, date)
 *   id        INTEGER PRIMARY KEY AUTOINCREMENT
 *   amount    INTEGER NOT NULL, must be greater than 0 (PKR)
 *   category  TEXT NOT NULL
 *   note      TEXT (may be empty)
 *   date      TEXT NOT NULL, stored as yyyy-MM-dd
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "pockettrack.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE = "expenses";
    private static final String COL_ID = "id";
    private static final String COL_AMOUNT = "amount";
    private static final String COL_CATEGORY = "category";
    private static final String COL_NOTE = "note";
    private static final String COL_DATE = "date";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_AMOUNT + " INTEGER NOT NULL CHECK (" + COL_AMOUNT + " > 0), "
                + COL_CATEGORY + " TEXT NOT NULL, "
                + COL_NOTE + " TEXT, "
                + COL_DATE + " TEXT NOT NULL)");
        db.execSQL("CREATE INDEX idx_expenses_date ON " + TABLE + "(" + COL_DATE + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    // ---------- Create, update, delete ----------

    public long insertExpense(Transaction t) {
        return getWritableDatabase().insert(TABLE, null, toValues(t));
    }

    public int updateExpense(Transaction t) {
        return getWritableDatabase().update(TABLE, toValues(t),
                COL_ID + " = ?", new String[]{String.valueOf(t.getId())});
    }

    public int deleteExpense(int id) {
        return getWritableDatabase().delete(TABLE,
                COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    // ---------- Read ----------

    public Transaction getExpense(int id) {
        try (Cursor c = getReadableDatabase().query(TABLE, null,
                COL_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    /**
     * Newest first. Every filter is optional (pass null to skip it).
     * search matches the note or the category; fromDate and toDate are yyyy-MM-dd, inclusive.
     */
    public List<Transaction> getExpenses(String search, String category,
                                         String fromDate, String toDate) {
        StringBuilder where = new StringBuilder("1 = 1");
        List<String> args = new ArrayList<>();

        if (search != null && !search.trim().isEmpty()) {
            where.append(" AND (").append(COL_NOTE).append(" LIKE ? OR ")
                    .append(COL_CATEGORY).append(" LIKE ?)");
            String like = "%" + search.trim() + "%";
            args.add(like);
            args.add(like);
        }
        if (category != null) {
            where.append(" AND ").append(COL_CATEGORY).append(" = ?");
            args.add(category);
        }
        if (fromDate != null) {
            where.append(" AND ").append(COL_DATE).append(" >= ?");
            args.add(fromDate);
        }
        if (toDate != null) {
            where.append(" AND ").append(COL_DATE).append(" <= ?");
            args.add(toDate);
        }

        List<Transaction> result = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(TABLE, null, where.toString(),
                args.toArray(new String[0]), null, null,
                COL_DATE + " DESC, " + COL_ID + " DESC")) {
            while (c.moveToNext()) {
                result.add(fromCursor(c));
            }
        }
        return result;
    }

    /** Sum of amounts. category, fromDate and toDate are optional (null skips them). */
    public int getTotal(String category, String fromDate, String toDate) {
        StringBuilder sql = new StringBuilder(
                "SELECT COALESCE(SUM(" + COL_AMOUNT + "), 0) FROM " + TABLE + " WHERE 1 = 1");
        List<String> args = new ArrayList<>();
        if (category != null) {
            sql.append(" AND ").append(COL_CATEGORY).append(" = ?");
            args.add(category);
        }
        if (fromDate != null) {
            sql.append(" AND ").append(COL_DATE).append(" >= ?");
            args.add(fromDate);
        }
        if (toDate != null) {
            sql.append(" AND ").append(COL_DATE).append(" <= ?");
            args.add(toDate);
        }
        try (Cursor c = getReadableDatabase().rawQuery(sql.toString(), args.toArray(new String[0]))) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    // ---------- Helpers ----------

    private ContentValues toValues(Transaction t) {
        ContentValues v = new ContentValues();
        v.put(COL_AMOUNT, t.getAmount());
        v.put(COL_CATEGORY, t.getCategory());
        v.put(COL_NOTE, t.getNote() == null ? "" : t.getNote());
        v.put(COL_DATE, t.getDate());
        return v;
    }

    private Transaction fromCursor(Cursor c) {
        String note = c.getString(c.getColumnIndexOrThrow(COL_NOTE));
        return new Transaction(
                c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)),
                note == null ? "" : note,
                c.getInt(c.getColumnIndexOrThrow(COL_AMOUNT)),
                c.getString(c.getColumnIndexOrThrow(COL_DATE)));
    }
}
