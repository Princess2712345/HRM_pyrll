package com.example.hrm_pyrll.data;

public class LateRecord {

    public final String id;
    public final String employeeId;
    public final String employeeName;
    public final String date;
    public final int timeInMinutes;
    public final int lateMinutes;
    public ApprovalStatus status;

    public LateRecord(String id, String employeeId, String employeeName,
                      String date, int timeInMinutes, int lateMinutes, ApprovalStatus status) {
        this.id = id;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.date = date;
        this.timeInMinutes = timeInMinutes;
        this.lateMinutes = lateMinutes;
        this.status = status;
    }
}
