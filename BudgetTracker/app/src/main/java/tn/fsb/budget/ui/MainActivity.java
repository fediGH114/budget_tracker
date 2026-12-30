package tn.fsb.budget.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

import tn.fsb.budget.R;
import tn.fsb.budget.data.TransactionDao;
import tn.fsb.budget.databinding.ActivityMainBinding;
import tn.fsb.budget.model.Transaction;
import tn.fsb.budget.util.Format;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding ui;
    private TransactionDao dao;
    private final List<Transaction> liste = new ArrayList<>();
    private TransactionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ui = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(ui.getRoot());

        dao = new TransactionDao(this);

        // RecyclerView : taille fixe, LayoutManager indispensable, séparateurs
        ui.recycler.setHasFixedSize(true);
        ui.recycler.setLayoutManager(new LinearLayoutManager(this));
        ui.recycler.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));

        adapter = new TransactionAdapter(liste);
        adapter.setOnItemClickListener(new TransactionAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                // Clic : ouvrir l'écran d'édition avec l'identifiant en extra
                Intent intent = new Intent(MainActivity.this, EditActivity.class);
                intent.putExtra(EditActivity.EXTRA_ID, liste.get(position).getId());
                startActivity(intent);
            }

            @Override
            public void onItemLongClick(int position) {
                confirmerSuppression(position);
            }
        });
        ui.recycler.setAdapter(adapter);
    }

    /** Au retour d'un autre écran (ajout / édition), on recharge les données. */
    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        liste.clear();
        liste.addAll(dao.getAll());
        adapter.notifyDataSetChanged();   // changement global : on ne cible pas une position

        double income = dao.sumByType(Transaction.TYPE_INCOME);
        double expenses = dao.sumByType(Transaction.TYPE_EXPENSE);
        double balance = income - expenses;

        ui.tvIncome.setText(Format.money(income));
        ui.tvExpenses.setText(Format.money(expenses));
        ui.tvBalance.setText(Format.money(balance));
        ui.tvBalance.setTextColor(getResources().getColor(
                balance >= 0 ? R.color.income : R.color.expense, getTheme()));

        ui.tvEmpty.setVisibility(liste.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Référencé par android:onClick="onAjouter" dans le layout. */
    public void onAjouter(View btn) {
        startActivity(new Intent(this, EditActivity.class));
    }

    private void confirmerSuppression(final int position) {
        final Transaction t = liste.get(position);
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, t.getTitle()))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    dao.delete(t.getId());
                    liste.remove(position);
                    adapter.notifyItemRemoved(position);
                    Toast.makeText(this, R.string.deleted, Toast.LENGTH_SHORT).show();
                    refresh();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_stats) {
            startActivity(new Intent(this, StatsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
