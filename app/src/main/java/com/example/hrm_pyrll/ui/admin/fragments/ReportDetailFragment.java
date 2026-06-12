package com.example.hrm_pyrll.ui.admin.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.data.AttendanceData;
import com.example.hrm_pyrll.data.PayrollCalculator;
import com.example.hrm_pyrll.data.PayrollData;
import com.example.hrm_pyrll.data.PayrollEmployee;
import com.example.hrm_pyrll.data.ReportType;
import com.example.hrm_pyrll.data.TimeRecord;
import com.example.hrm_pyrll.ui.admin.AdminUiHelper;
import com.example.hrm_pyrll.ui.admin.EmployeeStatusUi;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportDetailFragment extends Fragment {

    private static final String ARG_REPORT_TYPE = "report_type";

    private LayoutInflater inflater;
    private LinearLayout contentList;

    public static ReportDetailFragment newInstance(ReportType reportType) {
        ReportDetailFragment fragment = new ReportDetailFragment();
        Bundle args = new Bundle();
        args.putString(ARG_REPORT_TYPE, reportType.name());
        fragment.setArguments(args);
        return fragment;
    }

    public ReportDetailFragment() {
        super(R.layout.fragment_report_detail);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        inflater = LayoutInflater.from(requireContext());
        contentList = view.findViewById(R.id.report_content_list);

        ReportType reportType = parseReportType();
        bindHeader(view, reportType);
        bindSummary(view, reportType);
        bindContent(reportType);
    }

    private ReportType parseReportType() {
        String value = getArguments() != null ? getArguments().getString(ARG_REPORT_TYPE, "") : "";
        try {
            return ReportType.valueOf(value);
        } catch (IllegalArgumentException e) {
            return ReportType.PAYROLL_SUMMARY;
        }
    }

    private void bindHeader(View view, ReportType reportType) {
        switch (reportType) {
            case ATTENDANCE:
                AdminUiHelper.bindHeaderWithBack(this, view, R.string.report_attendance, R.string.report_attendance_page_subtitle);
                setSectionLabel(view, R.string.attendance_breakdown);
                break;
            case EMPLOYEE_DIRECTORY:
                AdminUiHelper.bindHeaderWithBack(this, view, R.string.report_employee_dir, R.string.report_employee_dir_page_subtitle);
                setSectionLabel(view, R.string.directory_by_department);
                break;
            case TAX_CONTRIBUTIONS:
                AdminUiHelper.bindHeaderWithBack(this, view, R.string.report_tax, R.string.report_tax_page_subtitle);
                setSectionLabel(view, R.string.tax_breakdown);
                break;
            case PAYROLL_SUMMARY:
            default:
                AdminUiHelper.bindHeaderWithBack(this, view, R.string.report_payroll_summary, R.string.report_payroll_page_subtitle);
                setSectionLabel(view, R.string.payroll_breakdown);
                break;
        }
    }

    private void setSectionLabel(View view, @StringRes int labelRes) {
        TextView label = view.findViewById(R.id.tv_report_section_label);
        label.setText(labelRes);
    }

    private void bindSummary(View view, ReportType reportType) {
        TextView period = view.findViewById(R.id.tv_report_period);
        TextView summary = view.findViewById(R.id.tv_report_summary);
        TextView detail = view.findViewById(R.id.tv_report_summary_detail);
        PayrollData payrollData = PayrollData.getInstance();
        AttendanceData attendanceData = AttendanceData.getInstance();

        period.setText(getString(R.string.report_period, payrollData.getCurrentPeriod()));

        switch (reportType) {
            case ATTENDANCE:
                int totalRecords = 0;
                int totalLate = 0;
                for (PayrollData.EmployeeProfile profile : payrollData.getProfiles()) {
                    List<TimeRecord> records = attendanceData.getRecordsForEmployee(profile.id);
                    totalRecords += records.size();
                    for (TimeRecord record : records) {
                        totalLate += record.lateMinutes;
                    }
                }
                summary.setText(getString(R.string.report_attendance_summary, totalRecords));
                detail.setText(getString(
                        R.string.report_attendance_detail,
                        totalLate,
                        attendanceData.getPendingApprovalCount()
                ));
                break;
            case EMPLOYEE_DIRECTORY:
                summary.setText(getString(R.string.report_directory_summary, payrollData.getProfiles().size()));
                int active = 0;
                for (PayrollData.EmployeeProfile profile : payrollData.getProfiles()) {
                    if (profile.status == com.example.hrm_pyrll.data.EmployeeStatus.ACTIVE) {
                        active++;
                    }
                }
                detail.setText(getString(R.string.report_directory_detail, active));
                break;
            case TAX_CONTRIBUTIONS:
                PayrollCalculator.PayrollSummary taxSummary =
                        PayrollCalculator.calculate(payrollData.getSelectedEmployees());
                summary.setText(PayrollCalculator.formatCurrency(taxSummary.taxDeduction));
                detail.setText(getString(
                        R.string.report_tax_detail,
                        taxSummary.employeeCount,
                        PayrollCalculator.formatCurrency(taxSummary.grossPay)
                ));
                break;
            case PAYROLL_SUMMARY:
            default:
                PayrollCalculator.PayrollSummary payrollSummary = payrollData.getCurrentSummary();
                summary.setText(PayrollCalculator.formatCurrency(payrollSummary.netPay));
                detail.setText(getString(
                        R.string.report_payroll_detail,
                        payrollSummary.employeeCount,
                        PayrollCalculator.formatCurrency(payrollSummary.totalDeductions)
                ));
                break;
        }
    }

    private void bindContent(ReportType reportType) {
        contentList.removeAllViews();
        switch (reportType) {
            case ATTENDANCE:
                buildAttendanceReport();
                break;
            case EMPLOYEE_DIRECTORY:
                buildDirectoryReport();
                break;
            case TAX_CONTRIBUTIONS:
                buildTaxReport();
                break;
            case PAYROLL_SUMMARY:
            default:
                buildPayrollReport();
                break;
        }
    }

    private void buildPayrollReport() {
        PayrollData payrollData = PayrollData.getInstance();
        for (PayrollEmployee employee : payrollData.getSelectedEmployees()) {
            View section = inflater.inflate(R.layout.item_report_section, contentList, false);
            TextView title = section.findViewById(R.id.tv_section_title);
            TextView subtitle = section.findViewById(R.id.tv_section_subtitle);
            LinearLayout rows = section.findViewById(R.id.section_rows);

            title.setText(employee.name);
            subtitle.setVisibility(View.VISIBLE);
            subtitle.setText(employee.role);

            addRow(rows, R.string.gross_pay, PayrollCalculator.formatCurrency(employee.monthlySalary));
            addRow(rows, R.string.leave_deduction, PayrollCalculator.formatCurrency(
                    PayrollCalculator.leaveDeduction(employee)));
            addRow(rows, R.string.late_deduction, PayrollCalculator.formatCurrency(
                    PayrollCalculator.lateDeduction(employee)));
            addRow(rows, R.string.overtime_pay, PayrollCalculator.formatCurrency(
                    PayrollCalculator.overtimePay(employee)));
            addRow(rows, R.string.tax_deduction, PayrollCalculator.formatCurrency(
                    PayrollCalculator.taxDeduction(employee)));
            addRow(rows, R.string.net_pay, PayrollCalculator.formatCurrency(
                    PayrollCalculator.netPay(employee)));

            addSection(section);
        }
        addTotalsSection(payrollData.getCurrentSummary());
    }

    private void addTotalsSection(PayrollCalculator.PayrollSummary summary) {
        View section = inflater.inflate(R.layout.item_report_section, contentList, false);
        TextView title = section.findViewById(R.id.tv_section_title);
        LinearLayout rows = section.findViewById(R.id.section_rows);
        title.setText(R.string.report_totals);

        addRow(rows, R.string.gross_pay, PayrollCalculator.formatCurrency(summary.grossPay));
        addRow(rows, R.string.leave_deduction, PayrollCalculator.formatCurrency(summary.leaveDeduction));
        addRow(rows, R.string.late_deduction, PayrollCalculator.formatCurrency(summary.lateDeduction));
        addRow(rows, R.string.overtime_pay, PayrollCalculator.formatCurrency(summary.overtimePay));
        addRow(rows, R.string.tax_deduction, PayrollCalculator.formatCurrency(summary.taxDeduction));
        addRow(rows, R.string.net_pay, PayrollCalculator.formatCurrency(summary.netPay));

        addSection(section);
    }

    private void buildAttendanceReport() {
        PayrollData payrollData = PayrollData.getInstance();
        AttendanceData attendanceData = AttendanceData.getInstance();

        for (PayrollData.EmployeeProfile profile : payrollData.getProfiles()) {
            List<TimeRecord> records = attendanceData.getRecordsForEmployee(profile.id);
            View section = inflater.inflate(R.layout.item_report_section, contentList, false);
            TextView title = section.findViewById(R.id.tv_section_title);
            TextView subtitle = section.findViewById(R.id.tv_section_subtitle);
            LinearLayout rows = section.findViewById(R.id.section_rows);

            title.setText(profile.name);
            subtitle.setVisibility(View.VISIBLE);
            subtitle.setText(employeeStatusLabel(profile));

            addRow(rows, R.string.report_punch_count, String.valueOf(records.size()));
            int lateMinutes = 0;
            for (TimeRecord record : records) {
                lateMinutes += record.lateMinutes;
            }
            addRow(rows, R.string.report_total_late, getString(R.string.late_minutes, lateMinutes));
            addRow(rows, R.string.report_approved_leave_days,
                    String.valueOf(attendanceData.getApprovedLeaveDays(profile.id)));

            if (records.isEmpty()) {
                addRow(rows, R.string.report_latest_punch, getString(R.string.no_pulled_records));
            } else {
                TimeRecord latest = records.get(0);
                String timeOut = latest.timeOutMinutes >= 0
                        ? AttendanceData.formatTime(latest.timeOutMinutes)
                        : getString(R.string.not_recorded);
                addRow(rows, R.string.report_latest_punch, getString(
                        R.string.report_punch_line,
                        latest.date,
                        AttendanceData.formatTime(latest.timeInMinutes),
                        timeOut
                ));
            }

            addSection(section);
        }
    }

    private void buildDirectoryReport() {
        PayrollData payrollData = PayrollData.getInstance();
        Map<String, List<PayrollData.EmployeeProfile>> grouped = new LinkedHashMap<>();

        for (PayrollData.EmployeeProfile profile : payrollData.getProfiles()) {
            String department = extractDepartment(profile.role);
            if (!grouped.containsKey(department)) {
                grouped.put(department, new ArrayList<PayrollData.EmployeeProfile>());
            }
            grouped.get(department).add(profile);
        }

        for (Map.Entry<String, List<PayrollData.EmployeeProfile>> entry : grouped.entrySet()) {
            View section = inflater.inflate(R.layout.item_report_section, contentList, false);
            TextView title = section.findViewById(R.id.tv_section_title);
            TextView subtitle = section.findViewById(R.id.tv_section_subtitle);
            LinearLayout rows = section.findViewById(R.id.section_rows);

            title.setText(entry.getKey());
            subtitle.setVisibility(View.VISIBLE);
            subtitle.setText(getString(R.string.report_staff_count, entry.getValue().size()));

            for (PayrollData.EmployeeProfile profile : entry.getValue()) {
                addRow(rows, profile.name, getString(
                        R.string.report_staff_line,
                        extractPosition(profile.role),
                        employeeStatusLabel(profile),
                        PayrollCalculator.formatCurrency(profile.monthlySalary)
                ));
            }

            addSection(section);
        }
    }

    private void buildTaxReport() {
        PayrollData payrollData = PayrollData.getInstance();
        double totalTax = 0;

        for (PayrollEmployee employee : payrollData.getSelectedEmployees()) {
            View section = inflater.inflate(R.layout.item_report_section, contentList, false);
            TextView title = section.findViewById(R.id.tv_section_title);
            TextView subtitle = section.findViewById(R.id.tv_section_subtitle);
            LinearLayout rows = section.findViewById(R.id.section_rows);

            double tax = PayrollCalculator.taxDeduction(employee);
            totalTax += tax;

            title.setText(employee.name);
            subtitle.setVisibility(View.VISIBLE);
            subtitle.setText(employee.role);

            addRow(rows, R.string.gross_pay, PayrollCalculator.formatCurrency(employee.monthlySalary));
            addRow(rows, R.string.report_tax_rate, PayrollCalculator.formatTaxRate());
            addRow(rows, R.string.tax_deduction, PayrollCalculator.formatCurrency(tax));
            addRow(rows, R.string.report_net_after_tax, PayrollCalculator.formatCurrency(
                    employee.monthlySalary - tax));

            addSection(section);
        }

        View totals = inflater.inflate(R.layout.item_report_section, contentList, false);
        TextView title = totals.findViewById(R.id.tv_section_title);
        LinearLayout rows = totals.findViewById(R.id.section_rows);
        title.setText(R.string.report_totals);
        addRow(rows, R.string.report_total_tax, PayrollCalculator.formatCurrency(totalTax));
        addSection(totals);
    }

    private void addRow(LinearLayout container, @StringRes int labelRes, String value) {
        addRow(container, getString(labelRes), value);
    }

    private void addRow(LinearLayout container, String label, String value) {
        View row = inflater.inflate(R.layout.item_report_data_row, container, false);
        TextView labelView = row.findViewById(R.id.tv_row_label);
        TextView valueView = row.findViewById(R.id.tv_row_value);
        labelView.setText(label);
        valueView.setText(value);
        container.addView(row);
    }

    private void addSection(View section) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
        contentList.addView(section, params);
    }

    private String employeeStatusLabel(PayrollData.EmployeeProfile profile) {
        return EmployeeStatusUi.getStatusLabel(requireContext(), profile.status);
    }

    private String extractDepartment(String role) {
        String[] parts = role.split(" · ");
        return parts.length > 1 ? parts[1].trim() : getString(R.string.general_department);
    }

    private String extractPosition(String role) {
        String[] parts = role.split(" · ");
        return parts[0].trim();
    }
}
