package tn.fsb.budget.ui;

import android.content.Context;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import tn.fsb.budget.R;
import tn.fsb.budget.databinding.ItemTransactionBinding;
import tn.fsb.budget.model.Transaction;
import tn.fsb.budget.util.Format;

/**
 * ViewHolder : mini-container des vues d'une ligne (via ViewBinding).
 * Il reçoit les clics puis déclenche l'écouteur fourni par l'adaptateur.
 */
public class TransactionViewHolder extends RecyclerView.ViewHolder
        implements View.OnClickListener, View.OnLongClickListener {

    private final ItemTransactionBinding ui;
    private TransactionAdapter.OnItemClickListener listener;

    public TransactionViewHolder(@NonNull ItemTransactionBinding ui) {
        super(ui.getRoot());
        this.ui = ui;
        itemView.setOnClickListener(this);
        itemView.setOnLongClickListener(this);
    }

    public void setOnItemClickListener(TransactionAdapter.OnItemClickListener l) {
        this.listener = l;
    }

    /** Appelée par l'adaptateur à chaque recyclage de la vue. */
    public void setTransaction(Transaction t) {
        Context ctx = itemView.getContext();
        ui.tvTitle.setText(t.getTitle());
        ui.tvSubtitle.setText(t.getCategory() + " • " + Format.date(t.getDate()));

        String sign = t.isIncome() ? "+" : "-";
        ui.tvAmount.setText(sign + Format.money(t.getAmount()));
        ui.tvAmount.setTextColor(ctx.getResources().getColor(
                t.isIncome() ? R.color.income : R.color.expense, ctx.getTheme()));
    }

    @Override
    public void onClick(View v) {
        int pos = getBindingAdapterPosition();
        if (listener != null && pos != RecyclerView.NO_POSITION) {
            listener.onItemClick(pos);
        }
    }

    @Override
    public boolean onLongClick(View v) {
        int pos = getBindingAdapterPosition();
        if (listener != null && pos != RecyclerView.NO_POSITION) {
            listener.onItemLongClick(pos);
            return true;
        }
        return false;
    }
}
