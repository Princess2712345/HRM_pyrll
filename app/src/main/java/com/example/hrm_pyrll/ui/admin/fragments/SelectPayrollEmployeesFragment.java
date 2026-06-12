package com.example.hrm_pyrll.ui.admin.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.data.PayrollCalculator;
import com.example.hrm_pyrll.data.PayrollData;
import com.example.hrm_pyrll.data.PayrollEmployee;
import com.example.hrm_pyrll.data.TaxSettings;
import com.example.hrm_pyrll.ui.admin.AdminUiHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.ArrayList;
import java.util.List;

public class SelectPayrollEmployeesFragment extends Fragment implements TaxSettings.OnTaxRateChangedListener {

    private PayrollData payrollData;
    private LinearLayout employeeList;
    private LayoutInflater inflater;
    private final List<MaterialCheckBox> checkBoxes = new ArrayList<>();

    private TextView tvLeaveDeduction;
    private TextView tvLateDeduction;
    private TextView tvTaxLabel;
    private TextView tvTaxDeduction;
    private TextView tvNetPay;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        this.inflater = inflater;
        return inflater.inflate(R.layout.fragment_select_payroll_employees, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        payrollData = PayrollData.getInstance();
        AdminUiHelper.bindHeaderWithBack(this, view, R.string.select_employees_title, R.string.select_employees_subtitle);

        employeeList = view.findViewById(R.id.employee_select_list);
        tvLeaveDeduction = view.findViewById(R.id.tv_leave_deduction);
        tvLateDeduction = view.findViewById(R.id.tv_late_deduction);
        tvTaxLabel = view.findViewById(R.id.tv_tax_label);
        tvTaxDeduction = view.findViewById(R.id.tv_tax_deduction);
        tvNetPay = view.findViewById(R.id.tv_net_pay);

        MaterialButton btnSelectAll = view.findViewById(R.id.btn_select_all);
        MaterialButton btnDeselectAll = view.findViewById(R.id.btn_deselect_all);
        MaterialButton btnApply = view.findViewById(R.id.btn_apply_selection);

        renderEmployeeList();
        updateSummary();

        btnSelectAll.setOnClickListener(v -> {
            payrollData.selectAll();
            syncCheckBoxes();
            updateSummary();
        });

        btnDeselectAll.setOnClickListener(v -> {
            payrollData.deselectAll();
            syncCheckBoxes();
            updateSummary();
        });

        TaxSettings.getInstance().addListener(this);

        btnApply.setOnClickListener(v -> {
            if (payrollData.getSelectedEmployees().isEmpty()) {
                Toast.makeText(requireContext(), R.string.select_at_least_one, Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(requireContext(), R.string.selection_applied, Toast.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().popBackStack();
        });
    }

    private void renderEmployeeList() {
        employeeList.removeAllViews();
        checkBoxes.clear();

        for (PayrollEmployee employee : payrollData.getAllEmployees()) {
            View item = inflater.inflate(R.layout.item_payroll_employee_select, employeeList, false);
            MaterialCheckBox checkBox = item.findViewById(R.id.cb_include);
            TextView name = item.findViewById(R.id.tv_employee_name);
            TextView role = item.findViewById(R.id.tv_employee_role);
            TextView deductionInfo = item.findViewById(R.id.tv_deduction_info);
            TextView netPay = item.findViewById(R.id.tv_net_pay);

            name.setText(employee.name);
            role.setText(employee.role);
            checkBox.setChecked(payrollData.isSelected(employee.id));
            bindEmployeeDeductions(employee, deductionInfo, netPay);

            checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                payrollData.setSelected(employee.id, isChecked);
                updateSummary();
            });

            checkBoxes.add(checkBox);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
            employeeList.addView(item, params);
        }
    }

    private void bindEmployeeDeductions(PayrollEmployee employee, TextView info, TextView netPay) {
        String leave = PayrollCalculator.formatCurrency(PayrollCalculator.leaveDeduction(employee));
        String late = PayrollCalculator.formatCurrency(PayrollCalculator.lateDeduction(employee));
        String overtime = PayrollCalculator.formatCurrency(PayrollCalculator.overtimePay(employee));
        String tax = PayrollCalculator.formatCurrency(PayrollCalculator.taxDeduction(employee));
        info.setText(getString(R.string.employee_deduction_line, leave, late, overtime, tax));
        netPay.setText(PayrollCalculator.formatCurrency(PayrollCalculator.netPay(employee)));
    }

    private void syncCheckBoxes() {
        List<PayrollEmployee> employees = payrollData.getAllEmployees();
        for (int i = 0; i < checkBoxes.size() && i < employees.size(); i++) {
            checkBoxes.get(i).setChecked(payrollData.isSelected(employees.get(i).id));
        }
    }

    @Override
    public void onDestroyView() {
        TaxSettings.getInstance().removeListener(this);
        super.onDestroyView();
    }

    @Override
    public void onTaxRateChanged(double newRatePercent) {
        updateSummary();
        renderEmployeeList();
    }

    private void updateSummary() {
        PayrollCalculator.PayrollSummary summary = payrollData.getCurrentSummary();
        tvLeaveDeduction.setText(PayrollCalculator.formatCurrency(summary.leaveDeduction));
        tvLateDeduction.setText(PayrollCalculator.formatCurrency(summary.lateDeduction));
        tvTaxLabel.setText(getString(R.string.tax_deduction_rate, PayrollCalculator.formatTaxRate()));
        tvTaxDeduction.setText(PayrollCalculator.formatCurrency(summary.taxDeduction));
        tvNetPay.setText(PayrollCalculator.formatCurrency(summary.netPay));
    }
}
