package com.example.pockettrack;

import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.progressindicator.LinearProgressIndicator;

public class StatisticsFragment extends Fragment {

    private boolean allTime = false;
    private TextView txtTotal;
    private View rootView;
    private LinearLayout categoryContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_statistics, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        UiHelper.setupAppBar(view.findViewById(R.id.appBar), "Spending Statistics", false, null);
        txtTotal = view.findViewById(R.id.txtTotal);
        rootView = view;
        categoryContainer = view.findViewById(R.id.categoryContainer);

        TextView chipPeriod = view.findViewById(R.id.chipPeriod);
        chipPeriod.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(requireContext(), chipPeriod);
            popup.getMenu().add(0, 0, 0, "This month");
            popup.getMenu().add(0, 1, 1, "All time");
            popup.setOnMenuItemClickListener(item -> {
                allTime = item.getItemId() == 1;
                chipPeriod.setText(item.getTitle());
                bind();
                return true;
            });
            popup.show();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        bind();
    }

    private void bind() {
        Context ctx = requireContext();
        DatabaseHelper db = DatabaseHelper.getInstance(ctx);
        String from = allTime ? null : DateUtil.monthStartIso();
        String to = allTime ? null : DateUtil.monthEndIso();

        int total = db.getTotal(null, from, to);
        txtTotal.setText(UiHelper.money(total));
        UiHelper.setTextIfPresent(rootView, "txtPeriodLabel",
                allTime ? "All time" : DateUtil.monthLabel());

        categoryContainer.removeAllViews();
        if (total == 0) {
            // Empty state: nothing recorded in this period
            TextView empty = new TextView(ctx);
            empty.setText("No expenses in this period yet");
            empty.setGravity(Gravity.CENTER);
            empty.setTextColor(ContextCompat.getColor(ctx, R.color.text_muted));
            int pad = (int) (16 * getResources().getDisplayMetrics().density);
            empty.setPadding(0, pad, 0, pad * 2);
            categoryContainer.addView(empty);
            return;
        }

        for (String cat : Categories.ALL) {
            int amount = db.getTotal(cat, from, to);
            int pct = Math.round(amount * 100f / total);
            int color = UiHelper.colorFor(ctx, cat);

            View row = LayoutInflater.from(ctx)
                    .inflate(R.layout.item_category_bar, categoryContainer, false);
            ImageView icon = row.findViewById(R.id.imgIcon);
            icon.setImageResource(UiHelper.iconFor(cat));
            icon.setColorFilter(color);
            ((TextView) row.findViewById(R.id.txtName)).setText(cat);
            ((TextView) row.findViewById(R.id.txtValue))
                    .setText(pct + "% \u00B7 " + UiHelper.money(amount));
            LinearProgressIndicator bar = row.findViewById(R.id.bar);
            bar.setIndicatorColor(color);
            bar.setProgress(pct);
            categoryContainer.addView(row);
        }
    }
}
