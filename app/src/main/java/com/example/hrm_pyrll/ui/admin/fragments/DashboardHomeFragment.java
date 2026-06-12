package com.example.hrm_pyrll.ui.admin.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.data.DashboardStats;
import com.example.hrm_pyrll.data.PayrollCalculator;

public class DashboardHomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        refreshDashboard(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        View view = getView();
        if (view != null) {
            refreshDashboard(view);
        }
    }

    private void refreshDashboard(View view) {
        bindStatCard(view.findViewById(R.id.card_employees), R.string.total_employees,
                String.valueOf(DashboardStats.getTotalEmployees()));
        bindStatCard(view.findViewById(R.id.card_payroll), R.string.monthly_payroll,
                PayrollCalculator.formatCurrency(DashboardStats.getMonthlyPayrollAmount()));
        bindStatCard(view.findViewById(R.id.card_attendance), R.string.present_today,
                String.valueOf(DashboardStats.getPresentToday()));
        bindStatCard(view.findViewById(R.id.card_leaves), R.string.pending_leaves,
                String.valueOf(DashboardStats.getPendingLeaves()));

        bindActivityItem(view.findViewById(R.id.activity_item_1),
                DashboardStats.getLatestActivityTitle(),
                getString(R.string.dashboard_activity_live));
        bindActivityItem(view.findViewById(R.id.activity_item_2),
                DashboardStats.getSecondaryActivityTitle(),
                getString(R.string.dashboard_activity_live));
        bindActivityItem(view.findViewById(R.id.activity_item_3),
                getString(R.string.dashboard_registered_employees,
                        DashboardStats.getTotalEmployees()),
                getString(R.string.dashboard_activity_live));
    }

    private void bindStatCard(View card, int labelRes, String value) {
        if (card == null) {
            return;
        }
        TextView label = card.findViewById(R.id.tv_stat_label);
        TextView statValue = card.findViewById(R.id.tv_stat_value);
        label.setText(labelRes);
        statValue.setText(value);
    }

    private void bindActivityItem(View item, String title, String time) {
        if (item == null) {
            return;
        }
        TextView titleView = item.findViewById(R.id.tv_activity_title);
        TextView timeView = item.findViewById(R.id.tv_activity_time);
        titleView.setText(title);
        timeView.setText(time);
    }
}
