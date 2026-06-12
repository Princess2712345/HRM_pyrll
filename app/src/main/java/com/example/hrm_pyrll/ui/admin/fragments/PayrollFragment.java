package com.example.hrm_pyrll.ui.admin.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.data.PayrollCalculator;
import com.example.hrm_pyrll.data.PayrollData;
import com.example.hrm_pyrll.ui.admin.AdminDashboardActivity;
import com.example.hrm_pyrll.ui.admin.AdminUiHelper;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class PayrollFragment extends Fragment {

    private PayrollData payrollData;
    private TextView tvCurrentPeriod;
    private TextView tvCurrentNetPay;
    private TextView tvCurrentStatus;
    private LinearLayout payrollList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_payroll, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        payrollData = PayrollData.getInstance();
        AdminUiHelper.bindHeader(view, R.string.payroll_title, R.string.payroll_subtitle);

        tvCurrentPeriod = view.findViewById(R.id.tv_current_period);
        tvCurrentNetPay = view.findViewById(R.id.tv_current_net_pay);
        tvCurrentStatus = view.findViewById(R.id.tv_current_status);
        payrollList = view.findViewById(R.id.payroll_list);

        View cardCurrentPeriod = view.findViewById(R.id.card_current_period);
        cardCurrentPeriod.setOnClickListener(v ->
                ((AdminDashboardActivity) requireActivity())
                        .openScreen(new SelectPayrollEmployeesFragment()));

        MaterialButton btnRun = view.findViewById(R.id.btn_run_payroll);
        btnRun.setOnClickListener(v ->
                ((AdminDashboardActivity) requireActivity()).openScreen(new RunPayrollFragment()));

        refreshScreen();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshScreen();
    }

    private void refreshScreen() {
        refreshCurrentPeriod();
        renderHistory();
    }

    private void refreshCurrentPeriod() {
        PayrollCalculator.PayrollSummary summary = payrollData.getCurrentSummary();
        tvCurrentPeriod.setText(payrollData.getCurrentPeriod());
        if (payrollData.hasProcessedPayroll()) {
            tvCurrentNetPay.setText(PayrollCalculator.formatCurrency(payrollData.getProcessedPayrollTotal()));
            tvCurrentStatus.setText(getString(
                    R.string.payroll_processed_for,
                    payrollData.getCurrentPeriod(),
                    summary.employeeCount
            ));
        } else {
            tvCurrentNetPay.setText(PayrollCalculator.formatCurrency(summary.netPay));
            tvCurrentStatus.setText(getString(R.string.payroll_pending_for, summary.employeeCount));
        }
    }

    private void renderHistory() {
        payrollList.removeAllViews();
        List<PayrollData.PayrollRunRecord> history = payrollData.getPayrollHistory();
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        if (history.isEmpty()) {
            TextView empty = new TextView(requireContext());
            empty.setText(R.string.no_payroll_history);
            empty.setTextColor(getResources().getColor(R.color.text_muted, null));
            empty.setTextSize(12f);
            payrollList.addView(empty);
            return;
        }

        for (PayrollData.PayrollRunRecord record : history) {
            AdminUiHelper.addPayrollItem(
                    inflater,
                    payrollList,
                    record.period,
                    PayrollCalculator.formatCurrency(record.netPay),
                    getString(R.string.payroll_history_employees, record.employeeCount),
                    getString(R.string.status_completed),
                    true
            );
        }
    }
}
