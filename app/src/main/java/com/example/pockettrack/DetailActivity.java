package com.example.pockettrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.ColorUtils;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class DetailActivity extends AppCompatActivity {

    private int id;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = DatabaseHelper.getInstance(this);
        id = getIntent().getIntExtra(AddExpenseActivity.EXTRA_ID, -1);

        UiHelper.setupAppBar(findViewById(R.id.appBar), "Transaction Detail", true, v -> finish());

        findViewById(R.id.btnEdit).setOnClickListener(v ->
                startActivity(new Intent(this, AddExpenseActivity.class)
                        .putExtra(AddExpenseActivity.EXTRA_ID, id)));

        findViewById(R.id.btnDelete).setOnClickListener(v -> {
            Transaction t = db.getExpense(id);
            if (t == null) {
                finish();
                return;
            }
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Delete expense?")
                    .setMessage("This will remove \"" + t.getNote() + "\" ("
                            + UiHelper.money(t.getAmount()) + ").")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Delete", (dialog, which) -> {
                        db.deleteExpense(id);
                        Toast.makeText(this, "Expense deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .show();
        });
    }

    /** Reload from the database every time, so the screen shows the edited values. */
    @Override
    protected void onResume() {
        super.onResume();
        Transaction t = db.getExpense(id);
        if (t == null) {
            finish();
            return;
        }
        int color = UiHelper.colorFor(this, t.getCategory());
        View badge = findViewById(R.id.badge);
        badge.getBackground().mutate().setTint(ColorUtils.setAlphaComponent(color, 30));
        ImageView icon = findViewById(R.id.imgIcon);
        icon.setImageResource(UiHelper.iconFor(t.getCategory()));
        icon.setColorFilter(color);

        ((TextView) findViewById(R.id.txtAmount)).setText(UiHelper.money(t.getAmount()));
        ((TextView) findViewById(R.id.txtCategoryTop)).setText(t.getCategory());
        ((TextView) findViewById(R.id.txtDate)).setText(DateUtil.formatDate(t.getDate()));
        ((TextView) findViewById(R.id.txtCategory)).setText(t.getCategory());
        ((TextView) findViewById(R.id.txtNote)).setText(
                t.getNote().isEmpty() ? "No note" : t.getNote());
    }
}
