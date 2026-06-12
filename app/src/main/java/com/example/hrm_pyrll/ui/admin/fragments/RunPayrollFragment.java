package com.example.hrm_pyrll.ui.admin.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.data.PayrollCalculator;
import com.example.hrm_pyrll.data.PayrollData;
import com.example.hrm_pyrll.data.TaxSettings;
import com.example.hrm_pyrll.ui.admin.AdminDashboardActivity;
import com.example.hrm_pyrll.ui.admin.AdminUiHelper;
import com.google.android.material.button.MaterialButton;

public class RunPayrollFragment extends Fragment implements TaxSettings.OnTaxRateChangedListener {

    private PayrollData payrollData;
    private TextView tvEmployeeCount;
    private TextView tvGrossPay;
    private TextView tvLeaveDeduction;
    private TextView tvLateDeduction;
    private TextView tvTaxLabel;
    private TextView tvTaxDeduction;
    private TextView tvNetPay;
    private EditText etPeriod;

    public RunPayrollFragment() {
        super(R.layout.fragment_run_payroll);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        payrollData = PayrollData.getInstance();
        AdminUiHelper.bindHeaderWithBack(this, view, R.string.run_payroll_title, R.string.run_payroll_subtitle);

        etPeriod = view.findViewById(R.id.et_period);
        tvEmployeeCount = view.findViewById(R.id.tv_employee_count);
        tvGrossPay = view.findViewById(R.id.tv_gross_pay);
        tvLeaveDeduction = view.findViewById(R.id.tv_leave_deduction);
        tvLateDeduction = view.findViewById(R.id.tv_late_deduction);
        tvTaxLabel = view.findViewById(R.id.tv_tax_label);
        tvTaxDeduction = view.findViewById(R.id.tv_tax_deduction);
        tvNetPay = view.findViewById(R.id.tv_net_pay);

        MaterialButton btnProcess = view.findViewById(R.id.btn_process_payroll);
        MaterialButton btnSelectEmployees = view.findViewById(R.id.btn_select_employees);

        etPeriod.setText(payrollData.getCurrentPeriod());
        refreshSummary();

        btnSelectEmployees.setOnClickListener(v ->
                ((AdminDashboardActivity) requireActivity())
                        .openScreen(new SelectPayrollEmployeesFragment()));

        btnProcess.setOnClickListener(v -> {
            if (payrollData.getSelectedEmployees().isEmpty()) {
                Toast.makeText(requireContext(), R.string.select_at_least_one, Toast.LENGTH_SHORT).show();
                return;
            }
            String period = etPeriod.getText().toString().trim();
            if (period.isEmpty()) {
                period = payrollData.getCurrentPeriod();
            }
            payrollData.processPayroll(period);
            Toast.makeText(requireContext(), R.string.payroll_processed, Toast.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().popBackStack();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        TaxSettings.getInstance().addListener(this);
        refreshSummary();
    }

    @Override
    public void onPause() {
        TaxSettings.getInstance().removeListener(this);
        super.onPause();
    }

    @Override
    public void onTaxRateChanged(double newRatePercent) {
        refreshSummary();
    }

    private void refreshSummary() {
        PayrollCalculator.PayrollSummary summary = payrollData.getCurrentSummary();
        tvEmployeeCount.setText(String.valueOf(summary.employeeCount));
        tvGrossPay.setText(PayrollCalculator.formatCurrency(summary.grossPay));
        tvLeaveDeduction.setText(PayrollCalculator.formatCurrency(summary.leaveDeduction));
        tvLateDeduction.setText(PayrollCalculator.formatCurrency(summary.lateDeduction));
        tvTaxLabel.setText(getString(R.string.tax_deduction_rate, PayrollCalculator.formatTaxRate()));
        tvTaxDeduction.setText(PayrollCalculator.formatCurrency(summary.taxDeduction));
        tvNetPay.setText(PayrollCalculator.formatCurrency(summary.netPay));
    }
}
