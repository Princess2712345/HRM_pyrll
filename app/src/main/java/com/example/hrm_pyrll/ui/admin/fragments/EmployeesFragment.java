package com.example.hrm_pyrll.ui.admin.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.data.PayrollData;
import com.example.hrm_pyrll.ui.admin.AdminDashboardActivity;
import com.example.hrm_pyrll.ui.admin.AdminUiHelper;
import com.example.hrm_pyrll.ui.admin.EmployeeStatusUi;
import java.util.List;

public class EmployeesFragment extends Fragment {

    private PayrollData payrollData;
    private LinearLayout employeeList;
    private LayoutInflater inflater;
    private String currentQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        this.inflater = inflater;
        return inflater.inflate(R.layout.fragment_employees, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        payrollData = PayrollData.getInstance();
        AdminUiHelper.bindHeader(view, R.string.employees_title, R.string.employees_subtitle);

        employeeList = view.findViewById(R.id.employee_list);
        EditText etSearch = view.findViewById(R.id.et_search);

        renderList(currentQuery);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s.toString().toLowerCase();
                renderList(currentQuery);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

    }

    @Override
    public void onResume() {
        super.onResume();
        renderList(currentQuery);
    }

    private void renderList(String query) {
        employeeList.removeAllViews();
        List<PayrollData.EmployeeProfile> profiles = payrollData.getProfiles();

        boolean hasVisibleEmployee = false;
        for (PayrollData.EmployeeProfile profile : profiles) {
            if (!query.isEmpty()
                    && !profile.name.toLowerCase().contains(query)
                    && !profile.role.toLowerCase().contains(query)) {
                continue;
            }

            View item = inflater.inflate(R.layout.item_employee, employeeList, false);
            TextView avatar = item.findViewById(R.id.tv_avatar);
            TextView nameView = item.findViewById(R.id.tv_employee_name);
            TextView roleView = item.findViewById(R.id.tv_employee_role);
            TextView statusView = item.findViewById(R.id.tv_employee_status);

            avatar.setText(profile.initials);
            nameView.setText(profile.name);
            roleView.setText(profile.role);
            EmployeeStatusUi.bindStatusBadge(requireContext(), statusView, profile.status);

            item.setOnClickListener(v ->
                    ((AdminDashboardActivity) requireActivity())
                            .openScreen(EmployeeDetailFragment.newInstance(profile.id)));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
            employeeList.addView(item, params);
            hasVisibleEmployee = true;
        }

        if (!hasVisibleEmployee) {
            TextView empty = new TextView(requireContext());
            empty.setText(R.string.no_employees_listed);
            empty.setTextColor(getResources().getColor(R.color.text_muted, null));
            empty.setTextSize(13f);
            employeeList.addView(empty);
        }
    }
}
