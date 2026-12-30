package tn.fsb.budget.ui;

import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;
import java.util.Map;

import tn.fsb.budget.R;
import tn.fsb.budget.data.TransactionDao;
import tn.fsb.budget.databinding.ActivityStatsBinding;
import tn.fsb.budget.util.Format;

public class StatsActivity extends AppCompatActivity {

    private ActivityStatsBinding ui;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ui = ActivityStatsBinding.inflate(getLayoutInflater());
        setContentView(ui.getRoot());
        setTitle(R.string.stats);

        Map<String, Double> data = new TransactionDao(this).sumExpensesByCategory();

        if (data.isEmpty()) {
            ui.pie.setVisibility(View.GONE);
            ui.tvLegend.setText(R.string.stats_empty);
            return;
        }

        double total = 0;
        for (double v : data.values()) {
            total += v;
        }

        double[] values = new double[data.size()];
        SpannableStringBuilder legend = new SpannableStringBuilder();
        int i = 0;
        for (Map.Entry<String, Double> e : data.entrySet()) {
            values[i] = e.getValue();

            int start = legend.length();
            legend.append("● ");
            legend.setSpan(new ForegroundColorSpan(PieChartView.colorAt(i)),
                    start, legend.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            legend.append(String.format(Locale.getDefault(), "%s : %s (%.0f%%)\n",
                    e.getKey(), Format.money(e.getValue()), 100 * e.getValue() / total));
            i++;
        }

        ui.pie.setValues(values);
        ui.tvLegend.setText(legend);
    }
}
