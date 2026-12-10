package com.example.pockettrack;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class AddExpenseActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "transaction_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_add_expense);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // If an id is passed in, this screen works as the Edit screen.
        int id = getIntent().getIntExtra(EXTRA_ID, -1);
        Transaction editing = DummyData.getById(id);
        boolean isEdit = editing != null;

        UiHelper.setupAppBar(findViewById(R.id.appBar),
                isEdit ? "Edit Expense" : "Add Expense", true, v -> finish());

        TextInputLayout tilAmount = findViewById(R.id.tilAmount);
        TextInputLayout tilDate = findViewById(R.id.tilDate);
        TextInputEditText edtAmount = findViewById(R.id.edtAmount);
        TextInputEditText edtDate = findViewById(R.id.edtDate);
        TextInputEditText edtNote = findViewById(R.id.edtNote);
        AutoCompleteTextView autoCategory = findViewById(R.id.autoCategory);
        MaterialButton btnSave = findViewById(R.id.btnSave);

        autoCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, DummyData.CATEGORIES));

        if (isEdit) {
            edtAmount.setText(String.valueOf(editing.getAmount()));
            autoCategory.setText(editing.getCategory(), false);
            edtDate.setText(editing.getDate());
            edtNote.setText(editing.getNote());
            btnSave.setText("Update Expense");
        } else {
            autoCategory.setText(DummyData.CATEGORIES[0], false);
            edtDate.setText(new SimpleDateFormat("d MMM yyyy", Locale.US).format(new Date()));
        }

        edtDate.setOnClickListener(v -> {
            MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Select date").build();
            picker.addOnPositiveButtonClickListener(selection -> {
                SimpleDateFormat f = new SimpleDateFormat("d MMM yyyy", Locale.US);
                f.setTimeZone(TimeZone.getTimeZone("UTC"));
                edtDate.setText(f.format(new Date(selection)));
            });
            picker.show(getSupportFragmentManager(), "date");
        });
        tilDate.setEndIconOnClickListener(v -> edtDate.performClick());

        btnSave.setOnClickListener(v -> {
            String text = edtAmount.getText() == null ? "" : edtAmount.getText().toString().trim();
            int amount = 0;
            try {
                amount = Integer.parseInt(text);
            } catch (NumberFormatException ignored) {
            }
            if (amount <= 0) {
                tilAmount.setError("Enter an amount greater than 0");
                return;
            }
            tilAmount.setError(null);
            Toast.makeText(this, isEdit ? "Expense updated (demo only, not stored yet)"
                    : "Expense saved (demo only, not stored yet)", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}