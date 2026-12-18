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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import java.util.List;

public class HistoryFragment extends Fragment {

    private String category = null;   // null means all categories
    private int dateMode = 0;         // 0 = all time, 1 = this month, 2 = last 7 days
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
            for (int i = 0; i < Categories.ALL.length; i++) {
                popup.getMenu().add(0, i + 1, i + 1, Categories.ALL[i]);
            }
            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == 0) {
                    category = null;
                    chipCategory.setText("Category");
                    chipCategory.setTextColor(
                            ContextCompat.getColor(requireContext(), R.color.text_main));
                } else {
                    category = item.getTitle().toString();
                    chipCategory.setText(category);
                    chipCategory.setTextColor(
                            ContextCompat.getColor(requireContext(), R.color.primary));
                }
                refresh();
                return true;
            });
            popup.show();
        });

        chipDate.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(requireContext(), chipDate);
            popup.getMenu().add(0, 0, 0, "All time");
            popup.getMenu().add(0, 1, 1, "This month");
            popup.getMenu().add(0, 2, 2, "Last 7 days");
            popup.setOnMenuItemClickListener(item -> {
                dateMode = item.getItemId();
                chipDate.setText(dateMode == 0 ? "Date" : item.getTitle());
                chipDate.setTextColor(ContextCompat.getColor(requireContext(),
                        dateMode == 0 ? R.color.text_main : R.color.primary));
                refresh();
                return true;
            });
            popup.show();
        });
    }

    /** Reload from the database whenever the screen comes back (after add, edit or delete). */
    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        String from = null;
        String to = null;
        if (dateMode == 1) {
            from = DateUtil.monthStartIso();
            to = DateUtil.monthEndIso();
        } else if (dateMode == 2) {
            from = DateUtil.daysAgoIso(6);
            to = DateUtil.todayIso();
        }

        List<Transaction> items = DatabaseHelper.getInstance(requireContext())
                .getExpenses(query, category, from, to);
        UiHelper.fillTransactionList(requireContext(), listContainer, items, null);
        listContainer.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);
        emptyState.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
