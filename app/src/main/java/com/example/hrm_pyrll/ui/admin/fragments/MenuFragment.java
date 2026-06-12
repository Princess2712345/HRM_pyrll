package com.example.hrm_pyrll.ui.admin.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.ui.admin.AdminDashboardActivity;

public class MenuFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_menu, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        bindMenuItem(view.findViewById(R.id.menu_run_payroll),
                R.drawable.ic_menu_run_payroll, R.string.action_run_payroll);
        bindMenuItem(view.findViewById(R.id.menu_time_attendance),
                R.drawable.ic_menu_time_in_out, R.string.action_time_in_out);
        bindMenuItem(view.findViewById(R.id.menu_approvals),
                R.drawable.ic_menu_approvals, R.string.action_approvals);
        bindMenuItem(view.findViewById(R.id.menu_view_reports),
                R.drawable.ic_menu_view_reports, R.string.action_view_reports);
        bindMenuItem(view.findViewById(R.id.menu_tax_contributions),
                R.drawable.ic_menu_tax, R.string.action_tax_contributions);

        AdminDashboardActivity activity = (AdminDashboardActivity) requireActivity();
        view.findViewById(R.id.menu_run_payroll).setOnClickListener(
                v -> activity.openScreen(new RunPayrollFragment()));
        view.findViewById(R.id.menu_time_attendance).setOnClickListener(
                v -> activity.openScreen(new TimeAttendanceFragment()));
        view.findViewById(R.id.menu_approvals).setOnClickListener(
                v -> activity.openScreen(new LeaveLateApprovalsFragment()));
        view.findViewById(R.id.menu_view_reports).setOnClickListener(
                v -> activity.openScreen(new ViewReportsFragment()));
        view.findViewById(R.id.menu_tax_contributions).setOnClickListener(
                v -> activity.openScreen(new TaxContributionsFragment()));
    }

    private void bindMenuItem(View item, int iconRes, int labelRes) {
        if (item == null) {
            return;
        }
        ImageView icon = item.findViewById(R.id.iv_menu_icon);
        TextView label = item.findViewById(R.id.tv_menu_label);
        icon.setImageResource(iconRes);
        label.setText(labelRes);
    }
}
