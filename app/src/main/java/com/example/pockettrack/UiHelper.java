package com.example.pockettrack;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import java.util.List;
import java.util.Locale;

public class UiHelper {

    public interface OnTransactionClick {
        void onClick(Transaction t);
    }

    public static int iconFor(String category) {
        switch (category) {
            case "Food": return R.drawable.ic_food;
            case "Transport": return R.drawable.ic_bus;
            case "Printing": return R.drawable.ic_print;
            case "Study supplies": return R.drawable.ic_book;
            default: return R.drawable.ic_phone;
        }
    }

    public static int colorFor(Context context, String category) {
        int res;
        switch (category) {
            case "Food": res = R.color.primary; break;
            case "Transport": res = R.color.accent; break;
            case "Printing":
            case "Study supplies": res = R.color.study; break;
            default: res = R.color.text_muted;
        }
        return ContextCompat.getColor(context, res);
    }

    public static String money(int amount) {
        return "PKR " + String.format(Locale.US, "%,d", amount);
    }

    /** Reusable component: builds one transaction card row. */
    public static View createTransactionRow(Context context, ViewGroup parent, Transaction t) {
        View row = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        int color = colorFor(context, t.getCategory());

        View badge = row.findViewById(R.id.badge);
        badge.getBackground().mutate().setTint(ColorUtils.setAlphaComponent(color, 30));

        ImageView icon = row.findViewById(R.id.imgIcon);
        icon.setImageResource(iconFor(t.getCategory()));
        icon.setColorFilter(color);

        ((TextView) row.findViewById(R.id.txtCategory)).setText(t.getCategory());
        ((TextView) row.findViewById(R.id.txtNote)).setText(t.getNote());
        ((TextView) row.findViewById(R.id.txtAmount)).setText("\u2212 " + money(t.getAmount()));
        ((TextView) row.findViewById(R.id.txtDate)).setText(DateUtil.formatDate(t.getDate()));
        return row;
    }

    /** Reusable component: fills a container with transaction rows and dividers. */
    public static void fillTransactionList(Context context, LinearLayout container,
                                           List<Transaction> items, OnTransactionClick listener) {
        container.removeAllViews();
        for (int i = 0; i < items.size(); i++) {
            Transaction t = items.get(i);
            View row = createTransactionRow(context, container, t);
            row.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onClick(t);
                } else {
                    context.startActivity(new Intent(context, DetailActivity.class)
                            .putExtra(AddExpenseActivity.EXTRA_ID, t.getId()));
                }
            });
            container.addView(row);
            if (i < items.size() - 1) {
                View divider = new View(context);
                divider.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 1));
                divider.setBackgroundColor(ContextCompat.getColor(context, R.color.border));
                container.addView(divider);
            }
        }
    }

    /** Reusable component: sets title and optional back button of the app bar. */
    public static void setupAppBar(View root, String title, boolean showBack,
                                   View.OnClickListener onBack) {
        ((TextView) root.findViewById(R.id.appBarTitle)).setText(title);
        View back = root.findViewById(R.id.btnBack);
        back.setVisibility(showBack ? View.VISIBLE : View.GONE);
        if (showBack) back.setOnClickListener(onBack);
    }

    /** Sets the text of a view looked up by its id name; does nothing if the layout has no such id. */
    public static void setTextIfPresent(View root, String idName, String text) {
        int id = root.getResources().getIdentifier(idName, "id", root.getContext().getPackageName());
        if (id == 0) return;
        View v = root.findViewById(id);
        if (v instanceof TextView) ((TextView) v).setText(text);
    }
}
