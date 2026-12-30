package tn.fsb.budget.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import tn.fsb.budget.data.BudgetContract.TransactionTable;
import tn.fsb.budget.model.Transaction;

/**
 * DAO (Data Access Object) : fait le lien entre la classe Transaction
 * et la table « transactions ». Utilise des Cursor pour lire les résultats.
 */
public class TransactionDao {

    private final BudgetDbHelper helper;

    public TransactionDao(Context context) {
        helper = new BudgetDbHelper(context.getApplicationContext());
    }

    // ---------- CREATE ----------
    public long insert(Transaction t) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.insert(TransactionTable.TABLE_NAME, null, toValues(t));
    }

    // ---------- UPDATE ----------
    public int update(Transaction t) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.update(TransactionTable.TABLE_NAME, toValues(t),
                TransactionTable._ID + " = ?",
                new String[]{String.valueOf(t.getId())});
    }

    // ---------- DELETE ----------
    public int delete(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(TransactionTable.TABLE_NAME,
                TransactionTable._ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    // ---------- READ ----------
    public Transaction getById(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.query(TransactionTable.TABLE_NAME, null,
                TransactionTable._ID + " = ?", new String[]{String.valueOf(id)},
                null, null, null)) {
            if (c.moveToFirst()) {
                return fromCursor(c);
            }
        }
        return null;
    }

    /** Toutes les opérations, la plus récente en premier. */
    public List<Transaction> getAll() {
        List<Transaction> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.query(TransactionTable.TABLE_NAME, null, null, null,
                null, null, TransactionTable.COL_DATE + " DESC, " + TransactionTable._ID + " DESC")) {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
        }
        return list;
    }

    /** Somme des montants pour un type donné (dépense ou revenu). */
    public double sumByType(int type) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT COALESCE(SUM(" + TransactionTable.COL_AMOUNT + "), 0) FROM "
                        + TransactionTable.TABLE_NAME
                        + " WHERE " + TransactionTable.COL_TYPE + " = ?",
                new String[]{String.valueOf(type)})) {
            return c.moveToFirst() ? c.getDouble(0) : 0;
        }
    }

    /** Total des dépenses par catégorie (pour le camembert). */
    public Map<String, Double> sumExpensesByCategory() {
        Map<String, Double> map = new LinkedHashMap<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT " + TransactionTable.COL_CATEGORY + ", SUM(" + TransactionTable.COL_AMOUNT + ")"
                        + " FROM " + TransactionTable.TABLE_NAME
                        + " WHERE " + TransactionTable.COL_TYPE + " = ?"
                        + " GROUP BY " + TransactionTable.COL_CATEGORY
                        + " ORDER BY 2 DESC",
                new String[]{String.valueOf(Transaction.TYPE_EXPENSE)})) {
            while (c.moveToNext()) {
                map.put(c.getString(0), c.getDouble(1));
            }
        }
        return map;
    }

    // ---------- conversions ----------
    private ContentValues toValues(Transaction t) {
        ContentValues v = new ContentValues();
        v.put(TransactionTable.COL_TITLE, t.getTitle());
        v.put(TransactionTable.COL_AMOUNT, t.getAmount());
        v.put(TransactionTable.COL_TYPE, t.getType());
        v.put(TransactionTable.COL_CATEGORY, t.getCategory());
        v.put(TransactionTable.COL_DATE, t.getDate());
        v.put(TransactionTable.COL_NOTE, t.getNote());
        return v;
    }

    private Transaction fromCursor(Cursor c) {
        return new Transaction(
                c.getLong(c.getColumnIndexOrThrow(TransactionTable._ID)),
                c.getString(c.getColumnIndexOrThrow(TransactionTable.COL_TITLE)),
                c.getDouble(c.getColumnIndexOrThrow(TransactionTable.COL_AMOUNT)),
                c.getInt(c.getColumnIndexOrThrow(TransactionTable.COL_TYPE)),
                c.getString(c.getColumnIndexOrThrow(TransactionTable.COL_CATEGORY)),
                c.getLong(c.getColumnIndexOrThrow(TransactionTable.COL_DATE)),
                c.getString(c.getColumnIndexOrThrow(TransactionTable.COL_NOTE)));
    }
}
