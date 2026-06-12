package com.example.hrm_pyrll.data;

public class LeaveRequest {

    public final String id;
    public final String employeeId;
    public final String employeeName;
    public final String date;
    public final int days;
    public final String reason;
    public ApprovalStatus status;

    public LeaveRequest(String id, String employeeId, String employeeName,
                        String date, int days, String reason, ApprovalStatus status) {
        this.id = id;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.date = date;
        this.days = days;
        this.reason = reason;
        this.status = status;
    }
}
