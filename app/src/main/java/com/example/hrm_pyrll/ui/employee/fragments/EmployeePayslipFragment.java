package com.example.hrm_pyrll.ui.employee.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.data.PayrollEmployee;
import com.example.hrm_pyrll.data.TaxSettings;
import com.example.hrm_pyrll.ui.admin.AdminUiHelper;
import com.example.hrm_pyrll.ui.employee.EmployeePortalHelper;

public class EmployeePayslipFragment extends Fragment implements TaxSettings.OnTaxRateChangedListener {

    private LinearLayout payslipRows;
    private TextView tvNoProfile;
    private LayoutInflater inflater;

    public EmployeePayslipFragment() {
        super(R.layout.fragment_employee_payslip);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        inflater = LayoutInflater.from(requireContext());
        AdminUiHelper.bindHeader(view, R.string.emp_nav_payslip, R.string.emp_payslip_subtitle);
        payslipRows = view.findViewById(R.id.payslip_rows);
        tvNoProfile = view.findViewById(R.id.tv_no_profile);
        refreshPayslip();
    }

    @Override
    public void onResume() {
        super.onResume();
        TaxSettings.getInstance().addListener(this);
        refreshPayslip();
    }

    @Override
    public void onPause() {
        TaxSettings.getInstance().removeListener(this);
        super.onPause();
    }

    @Override
    public void onTaxRateChanged(double newRatePercent) {
        refreshPayslip();
    }

    private void refreshPayslip() {
        PayrollEmployee employee = EmployeePortalHelper.getLinkedEmployee();
        if (employee == null) {
            payslipRows.setVisibility(View.GONE);
            tvNoProfile.setVisibility(View.VISIBLE);
            return;
        }
        payslipRows.setVisibility(View.VISIBLE);
        tvNoProfile.setVisibility(View.GONE);
        EmployeePortalHelper.bindPayslipRows(requireContext(), inflater, payslipRows, employee);
    }
}
