package com.example.hrm_pyrll.ui.employee;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.ui.employee.fragments.EmployeeAttendanceFragment;
import com.example.hrm_pyrll.ui.employee.fragments.EmployeeHomeFragment;
import com.example.hrm_pyrll.ui.employee.fragments.EmployeePayslipFragment;
import com.example.hrm_pyrll.ui.employee.fragments.EmployeeProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class EmployeeDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.employee_dashboard_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment;
            int itemId = item.getItemId();
            if (itemId == R.id.nav_emp_home) {
                fragment = new EmployeeHomeFragment();
            } else if (itemId == R.id.nav_emp_payslip) {
                fragment = new EmployeePayslipFragment();
            } else if (itemId == R.id.nav_emp_attendance) {
                fragment = new EmployeeAttendanceFragment();
            } else if (itemId == R.id.nav_emp_profile) {
                fragment = new EmployeeProfileFragment();
            } else {
                return false;
            }
            loadFragment(fragment);
            return true;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_emp_home);
        }
    }

    private void loadFragment(@NonNull Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
