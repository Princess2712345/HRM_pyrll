package com.example.hrm_pyrll.data;

public class PayrollEmployee {

    public final String id;
    public final String name;
    public final String role;
    public final String initials;
    public final double monthlySalary;
    public final int leaveDays;
    public final int lateMinutes;
    public final int overtimeMinutes;

    public PayrollEmployee(String id, String name, String role, String initials,
                           double monthlySalary, int leaveDays, int lateMinutes,
                           int overtimeMinutes) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.initials = initials;
        this.monthlySalary = monthlySalary;
        this.leaveDays = leaveDays;
        this.lateMinutes = lateMinutes;
        this.overtimeMinutes = overtimeMinutes;
    }
}
