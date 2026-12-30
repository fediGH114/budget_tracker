package tn.fsb.budget.data;

import android.provider.BaseColumns;

/**
 * Définition du modèle de la base (schéma), comme dans le cours SQLite.
 * Hériter de BaseColumns fournit le champ _id.
 */
public final class BudgetContract {

    private BudgetContract() { }

    public interface TransactionTable extends BaseColumns {
        String TABLE_NAME = "transactions";

        String COL_TITLE = "title";
        String COL_TITLE_TYPE = "TEXT NOT NULL";

        String COL_AMOUNT = "amount";
        String COL_AMOUNT_TYPE = "REAL NOT NULL";

        String COL_TYPE = "type";
        String COL_TYPE_TYPE = "INTEGER NOT NULL";

        String COL_CATEGORY = "category";
        String COL_CATEGORY_TYPE = "TEXT NOT NULL";

        String COL_DATE = "date";
        String COL_DATE_TYPE = "INTEGER NOT NULL";

        String COL_NOTE = "note";
        String COL_NOTE_TYPE = "TEXT";
    }
}
