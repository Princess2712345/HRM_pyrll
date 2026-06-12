package com.example.hrm_pyrll.ui.employee;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.StringRes;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.data.PayrollCalculator;
import com.example.hrm_pyrll.data.PayrollData;
import com.example.hrm_pyrll.data.PayrollEmployee;
import com.example.hrm_pyrll.data.ProcessedPayslip;
import com.example.hrm_pyrll.data.SessionManager;

public final class EmployeePortalHelper {

    private EmployeePortalHelper() {
    }

    public static PayrollEmployee getLinkedEmployee() {
        String employeeId = SessionManager.getEmployeeId();
        if (employeeId == null) {
            return null;
        }
        return PayrollData.getInstance().getEmployeeById(employeeId);
    }

    public static PayrollData.EmployeeProfile getLinkedProfile() {
        String employeeId = SessionManager.getEmployeeId();
        if (employeeId == null) {
            return null;
        }
        return PayrollData.getInstance().getProfileById(employeeId);
    }

    public static ProcessedPayslip getProcessedPayslip() {
        String employeeId = SessionManager.getEmployeeId();
        if (employeeId == null) {
            return null;
        }
        return PayrollData.getInstance().getProcessedPayslip(employeeId);
    }

    public static String getDisplayNetPay() {
        ProcessedPayslip processed = getProcessedPayslip();
        if (processed != null) {
            return PayrollCalculator.formatCurrency(processed.netPay);
        }
        PayrollEmployee employee = getLinkedEmployee();
        if (employee == null) {
            return "—";
        }
        return PayrollCalculator.formatCurrency(PayrollCalculator.netPay(employee));
    }

    public static void bindPayslipRows(Context context, LayoutInflater inflater,
                                       LinearLayout container, PayrollEmployee employee) {
        container.removeAllViews();
        if (employee == null) {
            return;
        }

        ProcessedPayslip processed = getProcessedPayslip();
        if (processed != null) {
            bindProcessedPayslipRows(context, inflater, container, processed);
            return;
        }

        addRow(context, inflater, container, R.string.gross_pay,
                PayrollCalculator.formatCurrency(employee.monthlySalary));
        addRow(context, inflater, container, R.string.leave_deduction,
                PayrollCalculator.formatCurrency(PayrollCalculator.leaveDeduction(employee)));
        addRow(context, inflater, container, R.string.late_deduction,
                PayrollCalculator.formatCurrency(PayrollCalculator.lateDeduction(employee)));
        addRow(context, inflater, container, R.string.overtime_pay,
                PayrollCalculator.formatCurrency(PayrollCalculator.overtimePay(employee)));
        addRow(context, inflater, container,
                context.getString(R.string.tax_deduction_rate, PayrollCalculator.formatTaxRate()),
                PayrollCalculator.formatCurrency(PayrollCalculator.taxDeduction(employee)));
        addPendingNotice(context, inflater, container);
        addNetPayRow(context, inflater, container,
                PayrollCalculator.formatCurrency(PayrollCalculator.netPay(employee)));
    }

    private static void bindProcessedPayslipRows(Context context, LayoutInflater inflater,
                                                 LinearLayout container, ProcessedPayslip processed) {
        addRow(context, inflater, container, R.string.gross_pay,
                PayrollCalculator.formatCurrency(processed.grossPay));
        addRow(context, inflater, container, R.string.leave_deduction,
                PayrollCalculator.formatCurrency(processed.leaveDeduction));
        addRow(context, inflater, container, R.string.late_deduction,
                PayrollCalculator.formatCurrency(processed.lateDeduction));
        addRow(context, inflater, container, R.string.overtime_pay,
                PayrollCalculator.formatCurrency(processed.overtimePay));
        addRow(context, inflater, container,
                context.getString(R.string.tax_deduction_rate, PayrollCalculator.formatTaxRate()),
                PayrollCalculator.formatCurrency(processed.taxDeduction));
        addRow(context, inflater, container, R.string.emp_payslip_period, processed.period);
        addNetPayRow(context, inflater, container,
                PayrollCalculator.formatCurrency(processed.netPay));
    }

    private static void addPendingNotice(Context context, LayoutInflater inflater, LinearLayout container) {
        TextView notice = new TextView(context);
        notice.setText(R.string.emp_payslip_pending);
        notice.setTextColor(context.getColor(R.color.text_muted));
        notice.setTextSize(11f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = 8;
        params.bottomMargin = 4;
        container.addView(notice, params);
    }

    private static void addNetPayRow(Context context, LayoutInflater inflater,
                                     LinearLayout container, String netPay) {
        View divider = new View(context);
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1));
        divider.setBackgroundColor(0xFFE0E0E0);
        LinearLayout.LayoutParams divParams = (LinearLayout.LayoutParams) divider.getLayoutParams();
        divParams.topMargin = 8;
        divParams.bottomMargin = 8;
        container.addView(divider);
        addRow(context, inflater, container, R.string.net_pay, netPay);
    }

    private static void addRow(Context context, LayoutInflater inflater, LinearLayout container,
                               @StringRes int labelRes, String value) {
        addRow(context, inflater, container, context.getString(labelRes), value);
    }

    private static void addRow(Context context, LayoutInflater inflater, LinearLayout container,
                               String label, String value) {
        View row = inflater.inflate(R.layout.item_report_data_row, container, false);
        TextView labelView = row.findViewById(R.id.tv_row_label);
        TextView valueView = row.findViewById(R.id.tv_row_value);
        labelView.setText(label);
        valueView.setText(value);
        if (label.equals(context.getString(R.string.net_pay))) {
            valueView.setTextColor(context.getColor(R.color.gradient_orange));
        }
        container.addView(row);
    }
}
