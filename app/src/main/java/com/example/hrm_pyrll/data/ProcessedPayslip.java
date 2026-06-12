package com.example.hrm_pyrll.data;

public class ProcessedPayslip {

    public final String employeeId;
    public final String period;
    public final double grossPay;
    public final double leaveDeduction;
    public final double lateDeduction;
    public final double overtimePay;
    public final double taxDeduction;
    public final double netPay;
    public final long processedAtMillis;

    public ProcessedPayslip(String employeeId, String period, double grossPay,
                            double leaveDeduction, double lateDeduction, double overtimePay,
                            double taxDeduction, double netPay, long processedAtMillis) {
        this.employeeId = employeeId;
        this.period = period;
        this.grossPay = grossPay;
        this.leaveDeduction = leaveDeduction;
        this.lateDeduction = lateDeduction;
        this.overtimePay = overtimePay;
        this.taxDeduction = taxDeduction;
        this.netPay = netPay;
        this.processedAtMillis = processedAtMillis;
    }
}
