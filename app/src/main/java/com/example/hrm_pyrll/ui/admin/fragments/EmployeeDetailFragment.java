package com.example.hrm_pyrll.ui.admin.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.data.AttendanceData;
import com.example.hrm_pyrll.data.EmployeeStatus;
import com.example.hrm_pyrll.data.PayrollCalculator;
import com.example.hrm_pyrll.data.PayrollData;
import com.example.hrm_pyrll.ui.admin.AdminUiHelper;
import com.example.hrm_pyrll.ui.admin.EmployeeStatusUi;
import com.google.android.material.button.MaterialButton;

public class EmployeeDetailFragment extends Fragment {

    private static final String ARG_EMPLOYEE_ID = "employee_id";

    private PayrollData payrollData;
    private PayrollData.EmployeeProfile profile;
    private EmployeeStatus selectedStatus;

    private MaterialButton btnActive;
    private MaterialButton btnInactive;
    private MaterialButton btnOnLeave;

    public static EmployeeDetailFragment newInstance(String employeeId) {
        EmployeeDetailFragment fragment = new EmployeeDetailFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EMPLOYEE_ID, employeeId);
        fragment.setArguments(args);
        return fragment;
    }

    public EmployeeDetailFragment() {
        super(R.layout.fragment_employee_detail);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        payrollData = PayrollData.getInstance();
        AdminUiHelper.bindHeaderWithBack(this, view, R.string.employee_detail_title, R.string.employee_detail_subtitle);

        String employeeId = getArguments() != null
                ? getArguments().getString(ARG_EMPLOYEE_ID, "")
                : "";
        profile = payrollData.getProfileById(employeeId);
        if (profile == null) {
            requireActivity().getSupportFragmentManager().popBackStack();
            return;
        }

        selectedStatus = profile.status;

        TextView avatar = view.findViewById(R.id.tv_avatar);
        TextView name = view.findViewById(R.id.tv_employee_name);
        TextView role = view.findViewById(R.id.tv_employee_role);
        TextView salary = view.findViewById(R.id.tv_employee_salary);
        btnActive = view.findViewById(R.id.btn_status_active);
        btnInactive = view.findViewById(R.id.btn_status_inactive);
        btnOnLeave = view.findViewById(R.id.btn_status_on_leave);
        MaterialButton btnSave = view.findViewById(R.id.btn_save_status);

        avatar.setText(profile.initials);
        name.setText(profile.name);
        role.setText(profile.role);
        salary.setText(getString(
                R.string.monthly_salary_value,
                PayrollCalculator.formatCurrency(profile.monthlySalary)
        ));

        updateStatusSelection();

        btnActive.setOnClickListener(v -> selectStatus(EmployeeStatus.ACTIVE));
        btnInactive.setOnClickListener(v -> selectStatus(EmployeeStatus.INACTIVE));
        btnOnLeave.setOnClickListener(v -> selectStatus(EmployeeStatus.ON_LEAVE));

        btnSave.setOnClickListener(v -> {
            payrollData.updateEmployeeStatus(profile.id, selectedStatus);
            if (selectedStatus == EmployeeStatus.ON_LEAVE) {
                AttendanceData.getInstance().recordAdminOnLeave(profile.id, profile.name);
            }
            Toast.makeText(requireContext(), R.string.status_saved, Toast.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().popBackStack();
        });
    }

    private void selectStatus(EmployeeStatus status) {
        selectedStatus = status;
        updateStatusSelection();
    }

    private void updateStatusSelection() {
        EmployeeStatusUi.highlightStatusButton(btnActive, btnInactive, btnOnLeave, selectedStatus);
    }
}
