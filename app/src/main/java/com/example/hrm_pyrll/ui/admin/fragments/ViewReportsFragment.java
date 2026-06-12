package com.example.hrm_pyrll.ui.admin.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.data.ReportType;
import com.example.hrm_pyrll.ui.admin.AdminDashboardActivity;
import com.example.hrm_pyrll.ui.admin.AdminUiHelper;

public class ViewReportsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_view_reports, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        AdminUiHelper.bindHeaderWithBack(this, view, R.string.view_reports_title, R.string.view_reports_subtitle);

        LinearLayout reportList = view.findViewById(R.id.report_list);
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        AdminDashboardActivity activity = (AdminDashboardActivity) requireActivity();

        bindReport(inflater, reportList, R.drawable.ic_menu_run_payroll,
                R.string.report_payroll_summary, R.string.report_payroll_summary_desc,
                ReportType.PAYROLL_SUMMARY, activity);

        bindReport(inflater, reportList, R.drawable.ic_menu_mark_attendance,
                R.string.report_attendance, R.string.report_attendance_desc,
                ReportType.ATTENDANCE, activity);

        bindReport(inflater, reportList, R.drawable.ic_menu_add_employee,
                R.string.report_employee_dir, R.string.report_employee_dir_desc,
                ReportType.EMPLOYEE_DIRECTORY, activity);

        bindReport(inflater, reportList, R.drawable.ic_menu_view_reports,
                R.string.report_tax, R.string.report_tax_desc,
                ReportType.TAX_CONTRIBUTIONS, activity);
    }

    private void bindReport(LayoutInflater inflater, LinearLayout reportList, int iconRes,
                            int titleRes, int descRes, ReportType reportType,
                            AdminDashboardActivity activity) {
        View item = AdminUiHelper.addReportItem(inflater, reportList, iconRes,
                getString(titleRes), getString(descRes));
        item.setOnClickListener(v ->
                activity.openScreen(ReportDetailFragment.newInstance(reportType)));
    }
}
