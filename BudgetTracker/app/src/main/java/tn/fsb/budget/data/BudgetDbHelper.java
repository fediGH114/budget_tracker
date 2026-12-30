package tn.fsb.budget.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import tn.fsb.budget.data.BudgetContract.TransactionTable;

/**
 * Classe de connexion à la base : hérite de SQLiteOpenHelper et redéfinit
 * onCreate / onUpgrade (sans lien avec le cycle de vie d'une activité).
 */
public class BudgetDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "budget.db";
    private static final int DB_VERSION = 1;

    private static final String SQL_CREATE =
            "CREATE TABLE " + TransactionTable.TABLE_NAME + " ("
                    + TransactionTable._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + TransactionTable.COL_TITLE + " " + TransactionTable.COL_TITLE_TYPE + ", "
                    + TransactionTable.COL_AMOUNT + " " + TransactionTable.COL_AMOUNT_TYPE + ", "
                    + TransactionTable.COL_TYPE + " " + TransactionTable.COL_TYPE_TYPE + ", "
                    + TransactionTable.COL_CATEGORY + " " + TransactionTable.COL_CATEGORY_TYPE + ", "
                    + TransactionTable.COL_DATE + " " + TransactionTable.COL_DATE_TYPE + ", "
                    + TransactionTable.COL_NOTE + " " + TransactionTable.COL_NOTE_TYPE
                    + ")";

    private static final String SQL_DROP =
            "DROP TABLE IF EXISTS " + TransactionTable.TABLE_NAME;

    public BudgetDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Stratégie simple : on recrée la table (à remplacer par une vraie migration
        // si l'application est publiée avec des données utilisateur).
        db.execSQL(SQL_DROP);
        onCreate(db);
    }
}
