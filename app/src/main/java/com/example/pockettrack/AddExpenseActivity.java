package com.example.pockettrack;

import android.os.Bundle;
import android.text.InputFilter;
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

public class AddExpenseActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "transaction_id";
    private static final long MAX_AMOUNT = 10_000_000L;
    private static final int MAX_NOTE_LENGTH = 100;

    private String isoDate;   // the chosen date, stored as yyyy-MM-dd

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
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        int id = getIntent().getIntExtra(EXTRA_ID, -1);
        Transaction editing = id == -1 ? null : db.getExpense(id);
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

        edtNote.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_NOTE_LENGTH)});
        autoCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, Categories.ALL));

        if (isEdit) {
            edtAmount.setText(String.valueOf(editing.getAmount()));
            autoCategory.setText(editing.getCategory(), false);
            isoDate = editing.getDate();
            edtNote.setText(editing.getNote());
            btnSave.setText("Update Expense");
        } else {
            autoCategory.setText(Categories.ALL[0], false);
            isoDate = DateUtil.todayIso();
        }
        edtDate.setText(DateUtil.formatDate(isoDate));

        edtDate.setOnClickListener(v -> {
            MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Select date").build();
            picker.addOnPositiveButtonClickListener(selection -> {
                isoDate = DateUtil.isoFromUtcMillis(selection);
                edtDate.setText(DateUtil.formatDate(isoDate));
                tilDate.setError(null);
            });
            picker.show(getSupportFragmentManager(), "date");
        });
        tilDate.setEndIconOnClickListener(v -> edtDate.performClick());

        btnSave.setOnClickListener(v -> {
            boolean valid = true;

            // Amount: required, a number, greater than 0, not above the limit
            String text = edtAmount.getText() == null ? "" : edtAmount.getText().toString().trim();
            long amount = 0;
            if (text.isEmpty()) {
                tilAmount.setError("Amount is required");
                valid = false;
            } else {
                try {
                    amount = Long.parseLong(text);
                } catch (NumberFormatException e) {
                    amount = -1;
                }
                if (amount <= 0) {
                    tilAmount.setError("Enter an amount greater than 0");
                    valid = false;
                } else if (amount > MAX_AMOUNT) {
                    tilAmount.setError("Amount cannot exceed PKR 10,000,000");
                    valid = false;
                } else {
                    tilAmount.setError(null);
                }
            }

            // Date: cannot be in the future (yyyy-MM-dd strings compare correctly)
            if (isoDate.compareTo(DateUtil.todayIso()) > 0) {
                tilDate.setError("Date cannot be in the future");
                valid = false;
            } else {
                tilDate.setError(null);
            }

            if (!valid) return;

            String category = autoCategory.getText().toString().trim();
            String note = edtNote.getText() == null ? "" : edtNote.getText().toString().trim();
            Transaction t = new Transaction(isEdit ? editing.getId() : 0,
                    category, note, (int) amount, isoDate);

            if (isEdit) {
                db.updateExpense(t);
                Toast.makeText(this, "Expense updated", Toast.LENGTH_SHORT).show();
            } else {
                long newId = db.insertExpense(t);
                if (newId == -1) {
                    Toast.makeText(this, "Could not save the expense", Toast.LENGTH_SHORT).show();
                    return;
                }
                Toast.makeText(this, "Expense saved", Toast.LENGTH_SHORT).show();
            }
            finish();
        });
    }
}
