package com.example.pockettrack;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class BudgetFragment extends Fragment {

    private TextView txtUsed;
    private TextView txtSpent;
    private TextView txtBudget;
    private LinearProgressIndicator progress;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_budget, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        UiHelper.setupAppBar(view.findViewById(R.id.appBar), "Budget Settings", false, null);

        TextInputLayout tilBudget = view.findViewById(R.id.tilBudget);
        TextInputEditText edtBudget = view.findViewById(R.id.edtBudget);
        txtUsed = view.findViewById(R.id.txtUsed);
        txtSpent = view.findViewById(R.id.txtSpent);
        txtBudget = view.findViewById(R.id.txtBudget);
        progress = view.findViewById(R.id.progressStatus);

        edtBudget.setText(String.valueOf(DummyData.MONTHLY_BUDGET));
        updateStatus(DummyData.MONTHLY_BUDGET);

        view.findViewById(R.id.btnSaveSettings).setOnClickListener(v -> {
            String text = edtBudget.getText() == null ? "" : edtBudget.getText().toString().trim();
            int budget = 0;
            try {
                budget = Integer.parseInt(text);
            } catch (NumberFormatException ignored) {
            }
            if (budget <= 0) {
                tilBudget.setError("Enter a budget greater than 0");
                return;
            }
            tilBudget.setError(null);
            updateStatus(budget);
            Toast.makeText(requireContext(), "Settings saved (demo only, not stored yet)",
                    Toast.LENGTH_SHORT).show();
        });
    }

    private void updateStatus(int budget) {
        int spent = DummyData.getTotalSpent();
        int pct = Math.min(100, spent * 100 / budget);
        txtUsed.setText(pct + "% used");
        progress.setProgress(pct);
        txtSpent.setText(UiHelper.money(spent));
        txtBudget.setText(UiHelper.money(budget));
    }
}