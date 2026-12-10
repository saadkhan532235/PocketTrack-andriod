package com.example.pockettrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.List;

public class DashboardFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        int spent = DummyData.getTotalSpent();
        int remaining = DummyData.MONTHLY_BUDGET - spent;

        ((TextView) view.findViewById(R.id.txtRemaining)).setText(UiHelper.money(remaining));
        ((TextView) view.findViewById(R.id.txtIncome)).setText(UiHelper.money(DummyData.INCOME));
        ((TextView) view.findViewById(R.id.txtExpenses)).setText(UiHelper.money(spent));

        LinearProgressIndicator bar = view.findViewById(R.id.progressBudget);
        bar.setProgress(spent * 100 / DummyData.MONTHLY_BUDGET);

        List<Transaction> recent = DummyData.getTransactions().subList(0, 3);
        LinearLayout list = view.findViewById(R.id.recentContainer);
        UiHelper.fillTransactionList(requireContext(), list, recent, null);

        view.findViewById(R.id.txtSeeAll).setOnClickListener(v ->
                ((MainActivity) requireActivity()).selectTab(MainActivity.TAB_HISTORY));

        view.findViewById(R.id.btnAddExpense).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddExpenseActivity.class)));
    }
}