package com.example.hrm_pyrll.data;

import java.util.List;
import java.util.Locale;

public final class PayrollCalculator {

    private static final int WORK_DAYS_PER_MONTH = 22;
    private static final int HOURS_PER_DAY = 8;

    private PayrollCalculator() {
    }

    public static double getTaxRate() {
        return TaxSettings.getInstance().getTaxRate();
    }

    public static String formatTaxRate() {
        return TaxSettings.getInstance().formatRate();
    }

    public static double minuteRate(PayrollEmployee employee) {
        return employee.monthlySalary / WORK_DAYS_PER_MONTH / HOURS_PER_DAY / 60;
    }

    public static PayrollSummary calculate(List<PayrollEmployee> employees) {
        PayrollSummary summary = new PayrollSummary();
        summary.employeeCount = employees.size();

        for (PayrollEmployee employee : employees) {
            double gross = employee.monthlySalary;
            double leave = leaveDeduction(employee);
            double late = lateDeduction(employee);
            double tax = taxDeduction(employee);
            double overtime = overtimePay(employee);

            summary.grossPay += gross;
            summary.leaveDeduction += leave;
            summary.lateDeduction += late;
            summary.taxDeduction += tax;
            summary.overtimePay += overtime;
        }

        summary.totalDeductions = summary.leaveDeduction + summary.lateDeduction + summary.taxDeduction;
        summary.netPay = summary.grossPay - summary.totalDeductions + summary.overtimePay;
        return summary;
    }

    public static double leaveDeduction(PayrollEmployee employee) {
        if (employee.leaveDays <= 0) {
            return 0;
        }
        double dailyRate = employee.monthlySalary / WORK_DAYS_PER_MONTH;
        return dailyRate * employee.leaveDays;
    }

    public static double lateDeduction(PayrollEmployee employee) {
        if (employee.lateMinutes <= 0) {
            return 0;
        }
        return minuteRate(employee) * employee.lateMinutes;
    }

    public static double overtimePay(PayrollEmployee employee) {
        if (employee.overtimeMinutes <= 0) {
            return 0;
        }
        return minuteRate(employee) * employee.overtimeMinutes;
    }

    public static double taxDeduction(PayrollEmployee employee) {
        return employee.monthlySalary * getTaxRate();
    }

    public static double netPay(PayrollEmployee employee) {
        return employee.monthlySalary
                - leaveDeduction(employee)
                - lateDeduction(employee)
                - taxDeduction(employee)
                + overtimePay(employee);
    }

    public static String formatCurrency(double amount) {
        return String.format(Locale.getDefault(), "₱%,.0f", amount);
    }

    public static class PayrollSummary {
        public int employeeCount;
        public double grossPay;
        public double leaveDeduction;
        public double lateDeduction;
        public double taxDeduction;
        public double overtimePay;
        public double totalDeductions;
        public double netPay;
    }
}
