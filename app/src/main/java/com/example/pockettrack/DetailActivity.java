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

        int id = getIntent().getIntExtra(AddExpenseActivity.EXTRA_ID, -1);
        Transaction t = DummyData.getById(id);
        if (t == null) {
            finish();
            return;
        }

        UiHelper.setupAppBar(findViewById(R.id.appBar), "Transaction Detail", true, v -> finish());

        int color = UiHelper.colorFor(this, t.getCategory());
        View badge = findViewById(R.id.badge);
        badge.getBackground().mutate().setTint(ColorUtils.setAlphaComponent(color, 30));
        ImageView icon = findViewById(R.id.imgIcon);
        icon.setImageResource(UiHelper.iconFor(t.getCategory()));
        icon.setColorFilter(color);

        ((TextView) findViewById(R.id.txtAmount)).setText(UiHelper.money(t.getAmount()));
        ((TextView) findViewById(R.id.txtCategoryTop)).setText(t.getCategory());
        ((TextView) findViewById(R.id.txtDate)).setText(t.getDate());
        ((TextView) findViewById(R.id.txtCategory)).setText(t.getCategory());
        ((TextView) findViewById(R.id.txtNote)).setText(t.getNote());

        findViewById(R.id.btnEdit).setOnClickListener(v ->
                startActivity(new Intent(this, AddExpenseActivity.class)
                        .putExtra(AddExpenseActivity.EXTRA_ID, t.getId())));

        findViewById(R.id.btnDelete).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Delete expense?")
                        .setMessage("This will remove \"" + t.getNote() + "\" ("
                                + UiHelper.money(t.getAmount()) + ").")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Delete", (dialog, which) -> {
                            Toast.makeText(this, "Deleted (demo only, not stored yet)",
                                    Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .show());
    }
}