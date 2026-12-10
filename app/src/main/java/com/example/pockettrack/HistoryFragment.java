package com.example.pockettrack;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HistoryFragment extends Fragment {

    private String category = null;   // null means all categories
    private String query = "";
    private LinearLayout listContainer;
    private View emptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        UiHelper.setupAppBar(view.findViewById(R.id.appBar), "Transaction History", false, null);

        listContainer = view.findViewById(R.id.listContainer);
        emptyState = view.findViewById(R.id.emptyState);
        TextView chipCategory = view.findViewById(R.id.chipCategory);
        TextView chipDate = view.findViewById(R.id.chipDate);
        EditText edtSearch = view.findViewById(R.id.edtSearch);

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString();
                refresh();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        chipCategory.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(requireContext(), chipCategory);
            popup.getMenu().add(0, 0, 0, "All categories");
            for (int i = 0; i < DummyData.CATEGORIES.length; i++) {
                popup.getMenu().add(0, i + 1, i + 1, DummyData.CATEGORIES[i]);
            }
            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == 0) {
                    category = null;
                    chipCategory.setText("Category");
                    chipCategory.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_main));
                } else {
                    category = item.getTitle().toString();
                    chipCategory.setText(category);
                    chipCategory.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary));
                }
                refresh();
                return true;
            });
            popup.show();
        });

        chipDate.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Date filter will be added in Assignment 3",
                        Toast.LENGTH_SHORT).show());

        refresh();
    }

    private void refresh() {
        String q = query.toLowerCase(Locale.ROOT).trim();
        List<Transaction> filtered = new ArrayList<>();
        for (Transaction t : DummyData.getTransactions()) {
            boolean categoryOk = category == null || t.getCategory().equals(category);
            boolean textOk = q.isEmpty()
                    || t.getNote().toLowerCase(Locale.ROOT).contains(q)
                    || t.getCategory().toLowerCase(Locale.ROOT).contains(q);
            if (categoryOk && textOk) filtered.add(t);
        }
        UiHelper.fillTransactionList(requireContext(), listContainer, filtered, null);
        listContainer.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
        emptyState.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }
}