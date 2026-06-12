package com.example.hrm_pyrll.data;

import java.util.List;

public final class DashboardStats {

    private DashboardStats() {
    }

    public static int getTotalEmployees() {
        return PayrollData.getInstance().getProfiles().size();
    }

    public static double getMonthlyPayrollAmount() {
        PayrollData payrollData = PayrollData.getInstance();
        if (payrollData.hasProcessedPayroll()) {
            return payrollData.getProcessedPayrollTotal();
        }
        return PayrollCalculator.calculate(payrollData.getAllEmployees()).netPay;
    }

    public static int getPresentToday() {
        AttendanceData attendanceData = AttendanceData.getInstance();
        int present = 0;
        for (PayrollData.EmployeeProfile profile : PayrollData.getInstance().getProfiles()) {
            TimeRecord today = attendanceData.getTodayRecord(profile.id);
            if (today != null && today.timeInMinutes > 0) {
                present++;
            }
        }
        return present;
    }

    public static int getPendingLeaves() {
        AttendanceData attendanceData = AttendanceData.getInstance();
        int pendingRequests = attendanceData.getPendingLeaveRequests().size();
        int onLeaveEmployees = 0;
        int totalLeaveDays = 0;

        for (PayrollData.EmployeeProfile profile : PayrollData.getInstance().getProfiles()) {
            if (profile.status == EmployeeStatus.ON_LEAVE) {
                onLeaveEmployees++;
            }
            totalLeaveDays += attendanceData.getApprovedLeaveDays(profile.id);
        }

        if (pendingRequests > 0) {
            return pendingRequests;
        }
        if (onLeaveEmployees > 0) {
            return onLeaveEmployees;
        }
        return totalLeaveDays;
    }

    public static String getLatestActivityTitle() {
        PayrollData payrollData = PayrollData.getInstance();
        List<PayrollData.PayrollRunRecord> history = payrollData.getPayrollHistory();
        if (!history.isEmpty()) {
            PayrollData.PayrollRunRecord latest = history.get(0);
            return "Payroll processed for " + latest.period;
        }
        int pending = AttendanceData.getInstance().getPendingApprovalCount();
        if (pending > 0) {
            return pending + " approval(s) pending review";
        }
        List<PayrollData.EmployeeProfile> profiles = payrollData.getProfiles();
        if (!profiles.isEmpty()) {
            PayrollData.EmployeeProfile latest = profiles.get(profiles.size() - 1);
            return "Employee registered: " + latest.name;
        }
        return "No employee activity yet";
    }

    public static String getSecondaryActivityTitle() {
        int present = getPresentToday();
        if (present > 0) {
            return present + " employee(s) punched in today";
        }
        int pendingLeaves = getPendingLeaves();
        if (pendingLeaves > 0) {
            return pendingLeaves + " leave record(s) in the system";
        }
        return "Waiting for employee registrations";
    }
}
