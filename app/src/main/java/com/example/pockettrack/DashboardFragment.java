package com.example.pockettrack;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.List;

public class DashboardFragment extends Fragment {

    private TextView txtRemaining;
    private TextView txtBudget;
    private TextView txtExpenses;
    private LinearProgressIndicator bar;
    private LinearLayout list;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        txtRemaining = view.findViewById(R.id.txtRemaining);
        txtBudget = view.findViewById(R.id.txtIncome);
        txtExpenses = view.findViewById(R.id.txtExpenses);
        bar = view.findViewById(R.id.progressBudget);
        list = view.findViewById(R.id.recentContainer);

        UiHelper.setTextIfPresent(view, "txtMonth", DateUtil.monthLabel());

        view.findViewById(R.id.txtSeeAll).setOnClickListener(v ->
                ((MainActivity) requireActivity()).selectTab(MainActivity.TAB_HISTORY));

        view.findViewById(R.id.btnAddExpense).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddExpenseActivity.class)));
    }

    /** Reload from the database whenever the screen comes back (after add, edit or delete). */
    @Override
    public void onResume() {
        super.onResume();
        Context ctx = requireContext();
        DatabaseHelper db = DatabaseHelper.getInstance(ctx);

        int budget = AppSettings.getBudget(ctx);
        int spent = db.getTotal(null, DateUtil.monthStartIso(), DateUtil.monthEndIso());
        int remaining = budget - spent;

        txtRemaining.setText(remaining < 0
                ? "\u2212 " + UiHelper.money(-remaining) : UiHelper.money(remaining));
        txtBudget.setText(UiHelper.money(budget));
        txtExpenses.setText(UiHelper.money(spent));
        bar.setProgress(budget > 0 ? (int) Math.min(100L, spent * 100L / budget) : 0);

        List<Transaction> all = db.getExpenses(null, null, null, null);
        List<Transaction> recent = all.size() > 3 ? all.subList(0, 3) : all;
        UiHelper.fillTransactionList(ctx, list, recent, null);
        if (recent.isEmpty()) {
            // Empty state: shown inside the list area
            TextView empty = new TextView(ctx);
            empty.setText("No expenses yet. Tap Add Expense to record your first one.");
            empty.setGravity(Gravity.CENTER);
            empty.setTextColor(ContextCompat.getColor(ctx, R.color.text_muted));
            int pad = (int) (24 * getResources().getDisplayMetrics().density);
            empty.setPadding(pad, pad, pad, pad);
            list.addView(empty);
        }
    }
}
