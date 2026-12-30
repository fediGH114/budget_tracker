package tn.fsb.budget.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import tn.fsb.budget.databinding.ItemTransactionBinding;
import tn.fsb.budget.model.Transaction;

/**
 * Adaptateur : contrôleur entre les données (la liste) et le RecyclerView.
 */
public class TransactionAdapter extends RecyclerView.Adapter<TransactionViewHolder> {

    /** Notre propre écouteur : reçoit la position de l'élément cliqué. */
    public interface OnItemClickListener {
        void onItemClick(int position);
        void onItemLongClick(int position);
    }

    private final List<Transaction> liste;   // partage de référence avec l'activité
    private OnItemClickListener listener;

    public TransactionAdapter(List<Transaction> liste) {
        this.liste = liste;
    }

    public void setOnItemClickListener(OnItemClickListener l) {
        this.listener = l;
    }

    @Override
    public int getItemCount() {
        return liste.size();
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTransactionBinding binding = ItemTransactionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TransactionViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        holder.setTransaction(liste.get(position));
        holder.setOnItemClickListener(listener);
    }
}
