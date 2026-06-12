package com.example.hrm_pyrll.ui.employee.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.data.AttendanceData;
import com.example.hrm_pyrll.data.PayrollCalculator;
import com.example.hrm_pyrll.data.PayrollData;
import com.example.hrm_pyrll.data.PayrollEmployee;
import com.example.hrm_pyrll.data.SessionManager;
import com.example.hrm_pyrll.data.TaxSettings;
import com.example.hrm_pyrll.ui.employee.EmployeePortalHelper;

public class EmployeeHomeFragment extends Fragment implements TaxSettings.OnTaxRateChangedListener {

    private TextView tvWelcome;
    private TextView tvNetPay;
    private TextView tvPayPeriod;
    private TextView tvAttendanceStat;
    private TextView tvLeaveStat;

    public EmployeeHomeFragment() {
        super(R.layout.fragment_employee_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvWelcome = view.findViewById(R.id.tv_welcome);
        tvNetPay = view.findViewById(R.id.tv_net_pay);
        tvPayPeriod = view.findViewById(R.id.tv_pay_period);

        View attendanceCard = view.findViewById(R.id.card_attendance);
        View leaveCard = view.findViewById(R.id.card_leave);
        tvAttendanceStat = attendanceCard.findViewById(R.id.tv_stat_value);
        tvLeaveStat = leaveCard.findViewById(R.id.tv_stat_value);
        attendanceCard.findViewById(R.id.tv_stat_label).setVisibility(View.VISIBLE);
        ((TextView) attendanceCard.findViewById(R.id.tv_stat_label))
                .setText(R.string.emp_punch_records);
        ((TextView) leaveCard.findViewById(R.id.tv_stat_label))
                .setText(R.string.emp_leave_days);

        refreshDashboard();
    }

    @Override
    public void onResume() {
        super.onResume();
        TaxSettings.getInstance().addListener(this);
        refreshDashboard();
    }

    @Override
    public void onPause() {
        TaxSettings.getInstance().removeListener(this);
        super.onPause();
    }

    @Override
    public void onTaxRateChanged(double newRatePercent) {
        refreshDashboard();
    }

    private void refreshDashboard() {
        String name = SessionManager.getCurrentUser() != null
                ? SessionManager.getCurrentUser().displayName
                : getString(R.string.employee);
        tvWelcome.setText(getString(R.string.emp_welcome, name));

        PayrollEmployee employee = EmployeePortalHelper.getLinkedEmployee();
        if (employee != null) {
            tvNetPay.setText(EmployeePortalHelper.getDisplayNetPay());
            if (EmployeePortalHelper.getProcessedPayslip() != null) {
                tvPayPeriod.setText(getString(
                        R.string.emp_payroll_processed,
                        EmployeePortalHelper.getProcessedPayslip().period
                ));
            } else {
                tvPayPeriod.setText(getString(
                        R.string.emp_pay_period_tax,
                        PayrollData.getInstance().getCurrentPeriod(),
                        PayrollCalculator.formatTaxRate()
                ));
            }
            tvAttendanceStat.setText(String.valueOf(
                    AttendanceData.getInstance().getRecordsForEmployee(employee.id).size()));
            tvLeaveStat.setText(String.valueOf(
                    AttendanceData.getInstance().getApprovedLeaveDays(employee.id)));
        } else {
            tvNetPay.setText("—");
            tvPayPeriod.setText(R.string.emp_no_profile_linked);
            tvAttendanceStat.setText("0");
            tvLeaveStat.setText("0");
        }
    }
}
