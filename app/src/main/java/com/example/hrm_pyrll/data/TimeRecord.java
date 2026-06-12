package com.example.hrm_pyrll.data;

public class TimeRecord {

    public final String id;
    public final String employeeId;
    public final String date;
    public final int timeInMinutes;
    public int timeOutMinutes;
    public int lateMinutes;
    public int overtimeMinutes;

    public TimeRecord(String id, String employeeId, String date,
                      int timeInMinutes, int timeOutMinutes, int lateMinutes) {
        this(id, employeeId, date, timeInMinutes, timeOutMinutes, lateMinutes, 0);
    }

    public TimeRecord(String id, String employeeId, String date,
                      int timeInMinutes, int timeOutMinutes, int lateMinutes,
                      int overtimeMinutes) {
        this.id = id;
        this.employeeId = employeeId;
        this.date = date;
        this.timeInMinutes = timeInMinutes;
        this.timeOutMinutes = timeOutMinutes;
        this.lateMinutes = lateMinutes;
        this.overtimeMinutes = overtimeMinutes;
    }
}
