package com.example.pockettrack;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Menu;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    static final int TAB_HOME = 1;
    static final int TAB_HISTORY = 2;
    static final int TAB_STATS = 3;
    static final int TAB_BUDGET = 4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        setupBottomNav();
    }

    private void setupBottomNav() {
        BottomNavigationView nav = findViewById(R.id.bottomNav);
        Menu menu = nav.getMenu();
        menu.add(Menu.NONE, TAB_HOME, 0, "Dashboard").setIcon(R.drawable.ic_home);
        menu.add(Menu.NONE, TAB_HISTORY, 1, "History").setIcon(R.drawable.ic_clock);
        menu.add(Menu.NONE, TAB_STATS, 2, "Statistics").setIcon(R.drawable.ic_chart);
        menu.add(Menu.NONE, TAB_BUDGET, 3, "Budget").setIcon(R.drawable.ic_wallet);

        int primary = ContextCompat.getColor(this, R.color.primary);
        int muted = ContextCompat.getColor(this, R.color.text_muted);
        ColorStateList colors = new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{primary, muted});
        nav.setItemIconTintList(colors);
        nav.setItemTextColor(colors);
        nav.setLabelVisibilityMode(NavigationBarView.LABEL_VISIBILITY_LABELED);

        nav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });
        nav.setSelectedItemId(TAB_HOME);
    }

    public void selectTab(int id) {
        ((BottomNavigationView) findViewById(R.id.bottomNav)).setSelectedItemId(id);
    }

    private void showTab(int id) {
        Fragment f;
        switch (id) {
            case TAB_HISTORY: f = PlaceholderFragment.newInstance("History"); break;
            case TAB_STATS: f = PlaceholderFragment.newInstance("Statistics"); break;
            case TAB_BUDGET: f = PlaceholderFragment.newInstance("Budget"); break;
            default: f = new DashboardFragment(); break;
        }
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, f)
                .commit();
    }
}