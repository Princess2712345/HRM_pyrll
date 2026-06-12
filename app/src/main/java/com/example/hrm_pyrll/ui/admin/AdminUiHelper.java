package com.example.hrm_pyrll.ui.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.example.hrm_pyrll.R;

public final class AdminUiHelper {

    private AdminUiHelper() {
    }

    public static void bindHeader(View root, @StringRes int titleRes, @StringRes int subtitleRes) {
        View header = root.findViewById(R.id.header);
        if (header == null) {
            return;
        }
        TextView title = header.findViewById(R.id.tv_header_title);
        TextView subtitle = header.findViewById(R.id.tv_header_subtitle);
        title.setText(titleRes);
        subtitle.setText(subtitleRes);
        View backButton = header.findViewById(R.id.btn_header_back);
        if (backButton != null) {
            backButton.setVisibility(View.GONE);
        }
    }

    public static void bindHeaderWithBack(Fragment fragment, View root,
                                          @StringRes int titleRes, @StringRes int subtitleRes) {
        bindHeader(root, titleRes, subtitleRes);
        View header = root.findViewById(R.id.header);
        if (header == null) {
            return;
        }
        View backButton = header.findViewById(R.id.btn_header_back);
        if (backButton == null) {
            return;
        }
        backButton.setVisibility(View.VISIBLE);
        backButton.setOnClickListener(v ->
                fragment.requireActivity().getSupportFragmentManager().popBackStack());
    }

    public static View addEmployeeItem(LayoutInflater inflater, LinearLayout container,
                                       String name, String role, String initials,
                                       String status, boolean active) {
        View item = inflater.inflate(R.layout.item_employee, container, false);
        TextView avatar = item.findViewById(R.id.tv_avatar);
        TextView nameView = item.findViewById(R.id.tv_employee_name);
        TextView roleView = item.findViewById(R.id.tv_employee_role);
        TextView statusView = item.findViewById(R.id.tv_employee_status);

        avatar.setText(initials);
        nameView.setText(name);
        roleView.setText(role);
        statusView.setText(status);
        statusView.setBackgroundResource(active ? R.drawable.bg_status_active : R.drawable.bg_status_pending);
        statusView.setTextColor(active ? 0xFF4CAF50 : 0xFFFF8C00);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = (int) (10 * container.getResources().getDisplayMetrics().density);
        container.addView(item, params);
        return item;
    }

    public static View addPayrollItem(LayoutInflater inflater, LinearLayout container,
                                      String period, String amount, String employees,
                                      String status, boolean completed) {
        View item = inflater.inflate(R.layout.item_payroll_run, container, false);
        TextView periodView = item.findViewById(R.id.tv_payroll_period);
        TextView amountView = item.findViewById(R.id.tv_payroll_amount);
        TextView employeesView = item.findViewById(R.id.tv_payroll_employees);
        TextView statusView = item.findViewById(R.id.tv_payroll_status);

        periodView.setText(period);
        amountView.setText(amount);
        employeesView.setText(employees);
        statusView.setText(status);
        statusView.setBackgroundResource(completed ? R.drawable.bg_status_active : R.drawable.bg_status_pending);
        statusView.setTextColor(completed ? 0xFF4CAF50 : 0xFFFF8C00);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = (int) (10 * container.getResources().getDisplayMetrics().density);
        container.addView(item, params);
        return item;
    }

    public static View addReportItem(LayoutInflater inflater, LinearLayout container,
                                     int iconRes, String title, String desc) {
        View item = inflater.inflate(R.layout.item_report, container, false);
        ImageView icon = item.findViewById(R.id.iv_report_icon);
        TextView titleView = item.findViewById(R.id.tv_report_title);
        TextView descView = item.findViewById(R.id.tv_report_desc);

        icon.setImageResource(iconRes);
        titleView.setText(title);
        descView.setText(desc);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = (int) (12 * container.getResources().getDisplayMetrics().density);
        container.addView(item, params);
        return item;
    }
}
