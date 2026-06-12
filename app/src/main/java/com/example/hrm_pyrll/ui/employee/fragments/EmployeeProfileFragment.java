package com.example.hrm_pyrll.ui.employee.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.data.PayrollData;
import com.example.hrm_pyrll.data.SessionManager;
import com.example.hrm_pyrll.data.UserAccount;
import com.example.hrm_pyrll.ui.admin.EmployeeStatusUi;
import com.example.hrm_pyrll.ui.auth.LoginActivity;
import com.google.android.material.button.MaterialButton;

public class EmployeeProfileFragment extends Fragment {

    public EmployeeProfileFragment() {
        super(R.layout.fragment_employee_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvName = view.findViewById(R.id.tv_profile_name);
        TextView tvEmail = view.findViewById(R.id.tv_profile_email);
        TextView tvRole = view.findViewById(R.id.tv_profile_role);
        TextView tvDepartment = view.findViewById(R.id.tv_profile_department);
        MaterialButton btnLogout = view.findViewById(R.id.btn_logout);

        UserAccount user = SessionManager.getCurrentUser();
        if (user != null) {
            tvName.setText(user.displayName);
            tvEmail.setText(user.email);
            tvRole.setText(R.string.role_employee);
        }

        PayrollData.EmployeeProfile profile = null;
        if (user != null && user.employeeId != null) {
            profile = PayrollData.getInstance().getProfileById(user.employeeId);
        }
        if (profile != null) {
            tvDepartment.setText(getString(
                    R.string.emp_profile_details,
                    profile.role,
                    EmployeeStatusUi.getStatusLabel(requireContext(), profile.status)
            ));
        } else {
            tvDepartment.setText(R.string.emp_no_profile_linked);
        }

        btnLogout.setOnClickListener(v -> {
            SessionManager.logout();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });
    }
}
