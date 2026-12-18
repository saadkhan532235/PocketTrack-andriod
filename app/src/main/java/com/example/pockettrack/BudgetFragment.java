package com.example.pockettrack;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class BudgetFragment extends Fragment {

    private static final long MAX_BUDGET = 10_000_000L;

    private TextView txtUsed;
    private TextView txtSpent;
    private TextView txtBudget;
    private LinearProgressIndicator progress;
    private SwitchCompat switchReminder;

    // Asks for the notification permission (Android 13+). Denied -> switch goes back off.
    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    enableReminder();
                } else {
                    switchReminder.setChecked(false);
                    Toast.makeText(requireContext(),
                            "Notification permission denied. Reminder stays off.",
                            Toast.LENGTH_LONG).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_budget, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Context ctx = requireContext();
        UiHelper.setupAppBar(view.findViewById(R.id.appBar), "Budget Settings", false, null);

        TextInputLayout tilBudget = view.findViewById(R.id.tilBudget);
        TextInputEditText edtBudget = view.findViewById(R.id.edtBudget);
        switchReminder = view.findViewById(R.id.switchReminder);
        txtUsed = view.findViewById(R.id.txtUsed);
        txtSpent = view.findViewById(R.id.txtSpent);
        txtBudget = view.findViewById(R.id.txtBudget);
        progress = view.findViewById(R.id.progressStatus);

        edtBudget.setText(String.valueOf(AppSettings.getBudget(ctx)));
        switchReminder.setChecked(AppSettings.isReminderOn(ctx));
        switchReminder.setOnCheckedChangeListener((button, isChecked) -> {
            if (!isChecked) {
                AppSettings.setReminderOn(ctx, false);
                ReminderHelper.cancel(ctx);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    && ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            } else {
                enableReminder();
            }
        });

        view.findViewById(R.id.btnSaveSettings).setOnClickListener(v -> {
            String text = edtBudget.getText() == null ? "" : edtBudget.getText().toString().trim();
            if (text.isEmpty()) {
                tilBudget.setError("Budget is required");
                return;
            }
            long budget;
            try {
                budget = Long.parseLong(text);
            } catch (NumberFormatException e) {
                budget = -1;
            }
            if (budget <= 0) {
                tilBudget.setError("Enter a budget greater than 0");
                return;
            }
            if (budget > MAX_BUDGET) {
                tilBudget.setError("Budget cannot exceed PKR 10,000,000");
                return;
            }
            tilBudget.setError(null);
            AppSettings.setBudget(ctx, (int) budget);
            updateStatus();
            Toast.makeText(ctx, "Settings saved", Toast.LENGTH_SHORT).show();
        });
    }

    private void enableReminder() {
        Context ctx = requireContext();
        if (!ReminderHelper.canNotify(ctx)) {
            // Notifications are blocked for the app in system settings
            switchReminder.setChecked(false);
            Toast.makeText(ctx, "Notifications are blocked. Enable them in system settings.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        AppSettings.setReminderOn(ctx, true);
        ReminderHelper.schedule(ctx);
        ReminderHelper.show(ctx, "Reminder is on",
                "PocketTrack will remind you every day at 8 PM to log your expenses.");
    }

    @Override
    public void onResume() {
        super.onResume();
        updateStatus();
    }

    private void updateStatus() {
        Context ctx = requireContext();
        int budget = AppSettings.getBudget(ctx);
        int spent = DatabaseHelper.getInstance(ctx)
                .getTotal(null, DateUtil.monthStartIso(), DateUtil.monthEndIso());
        int pct = (int) Math.min(100L, spent * 100L / budget);
        txtUsed.setText(pct + "% used");
        progress.setProgress(pct);
        txtSpent.setText(UiHelper.money(spent));
        txtBudget.setText(UiHelper.money(budget));
    }
}
