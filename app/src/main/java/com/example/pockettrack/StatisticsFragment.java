package com.example.pockettrack;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.progressindicator.LinearProgressIndicator;

public class StatisticsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_statistics, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Context ctx = requireContext();
        UiHelper.setupAppBar(view.findViewById(R.id.appBar), "Spending Statistics", false, null);

        int total = DummyData.getTotalSpent();
        ((TextView) view.findViewById(R.id.txtTotal)).setText(UiHelper.money(total));

        view.findViewById(R.id.chipPeriod).setOnClickListener(v ->
                Toast.makeText(ctx, "Other periods will be added in Assignment 3",
                        Toast.LENGTH_SHORT).show());

        LinearLayout container = view.findViewById(R.id.categoryContainer);
        for (String cat : DummyData.CATEGORIES) {
            int amount = DummyData.getTotalForCategory(cat);
            int pct = Math.round(amount * 100f / total);
            int color = UiHelper.colorFor(ctx, cat);

            View row = LayoutInflater.from(ctx).inflate(R.layout.item_category_bar, container, false);
            ImageView icon = row.findViewById(R.id.imgIcon);
            icon.setImageResource(UiHelper.iconFor(cat));
            icon.setColorFilter(color);
            ((TextView) row.findViewById(R.id.txtName)).setText(cat);
            ((TextView) row.findViewById(R.id.txtValue))
                    .setText(pct + "% \u00B7 " + UiHelper.money(amount));
            LinearProgressIndicator bar = row.findViewById(R.id.bar);
            bar.setIndicatorColor(color);
            bar.setProgress(pct);
            container.addView(row);
        }
    }
}