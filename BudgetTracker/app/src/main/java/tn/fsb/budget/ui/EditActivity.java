package tn.fsb.budget.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

import tn.fsb.budget.R;
import tn.fsb.budget.data.TransactionDao;
import tn.fsb.budget.databinding.ActivityEditBinding;
import tn.fsb.budget.model.Transaction;
import tn.fsb.budget.util.Format;

/**
 * Écran d'ajout / modification. Si l'Intent contient EXTRA_ID, on édite
 * l'opération correspondante, sinon on en crée une nouvelle.
 */
public class EditActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "idTransaction";

    private ActivityEditBinding ui;
    private TransactionDao dao;
    private long editId = -1;
    private long dateMillis = System.currentTimeMillis();
    private String[] categories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ui = ActivityEditBinding.inflate(getLayoutInflater());
        setContentView(ui.getRoot());

        dao = new TransactionDao(this);

        // Récupération de l'extra (valeur par défaut -1 = nouvelle opération)
        editId = getIntent().getLongExtra(EXTRA_ID, -1);

        // Les catégories dépendent du type (dépense / revenu)
        ui.rgType.setOnCheckedChangeListener((group, checkedId) -> chargerCategories(null));
        chargerCategories(null);

        ui.btnDate.setOnClickListener(v -> choisirDate());
        ui.btnSave.setOnClickListener(v -> enregistrer());
        ui.btnCancel.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });

        if (editId != -1) {
            setTitle(R.string.title_edit);
            Transaction t = dao.getById(editId);
            if (t != null) {
                remplir(t);
            } else {
                finish();   // opération introuvable
                return;
            }
        } else {
            setTitle(R.string.title_new);
        }
        afficherDate();
    }

    private void chargerCategories(String selection) {
        categories = getResources().getStringArray(
                ui.rbIncome.isChecked() ? R.array.categories_income : R.array.categories_expense);
        ArrayAdapter<String> a = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories);
        ui.spCategory.setAdapter(a);
        if (selection != null) {
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(selection)) {
                    ui.spCategory.setSelection(i);
                    break;
                }
            }
        }
    }

    private void remplir(Transaction t) {
        ui.edtTitle.setText(t.getTitle());
        ui.edtAmount.setText(String.valueOf(t.getAmount()));
        ui.edtNote.setText(t.getNote());
        dateMillis = t.getDate();
        if (t.isIncome()) {
            ui.rbIncome.setChecked(true);
        } else {
            ui.rbExpense.setChecked(true);
        }
        chargerCategories(t.getCategory());
    }

    private void afficherDate() {
        ui.btnDate.setText(Format.date(dateMillis));
    }

    private void choisirDate() {
        final Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(dateMillis);
        new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar c = Calendar.getInstance();
            c.set(year, month, day, 12, 0, 0);
            dateMillis = c.getTimeInMillis();
            afficherDate();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void enregistrer() {
        String title = ui.edtTitle.getText().toString().trim();
        if (title.isEmpty()) {
            ui.edtTitle.setError(getString(R.string.error_title));
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(ui.edtAmount.getText().toString().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            ui.edtAmount.setError(getString(R.string.error_amount));
            return;
        }
        if (amount <= 0) {
            ui.edtAmount.setError(getString(R.string.error_amount));
            return;
        }

        int type = ui.rbIncome.isChecked() ? Transaction.TYPE_INCOME : Transaction.TYPE_EXPENSE;
        String category = categories[ui.spCategory.getSelectedItemPosition()];
        String note = ui.edtNote.getText().toString().trim();

        Transaction t = new Transaction(editId, title, amount, type, category, dateMillis, note);
        if (editId == -1) {
            dao.insert(t);
        } else {
            dao.update(t);
        }

        Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();   // l'activité disparaît de la pile ; MainActivity se rafraîchit dans onResume
    }
}
