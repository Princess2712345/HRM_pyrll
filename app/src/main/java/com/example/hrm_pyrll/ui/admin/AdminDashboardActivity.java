package com.example.hrm_pyrll.ui.admin;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.ui.admin.fragments.DashboardHomeFragment;
import com.example.hrm_pyrll.ui.admin.fragments.EmployeesFragment;
import com.example.hrm_pyrll.ui.admin.fragments.MenuFragment;
import com.example.hrm_pyrll.ui.admin.fragments.PayrollFragment;
import com.example.hrm_pyrll.ui.admin.fragments.SettingsFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.admin_dashboard_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            clearBackStack();
            Fragment fragment;
            int itemId = item.getItemId();
            if (itemId == R.id.nav_dashboard) {
                fragment = new DashboardHomeFragment();
            } else if (itemId == R.id.nav_employees) {
                fragment = new EmployeesFragment();
            } else if (itemId == R.id.nav_payroll) {
                fragment = new PayrollFragment();
            } else if (itemId == R.id.nav_menu) {
                fragment = new MenuFragment();
            } else if (itemId == R.id.nav_settings) {
                fragment = new SettingsFragment();
            } else {
                return false;
            }
            loadFragment(fragment);
            return true;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_dashboard);
        }
    }

    public void openScreen(@NonNull Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }

    private void loadFragment(@NonNull Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void clearBackStack() {
        FragmentManager fm = getSupportFragmentManager();
        if (fm.getBackStackEntryCount() > 0) {
            fm.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        }
    }
}
