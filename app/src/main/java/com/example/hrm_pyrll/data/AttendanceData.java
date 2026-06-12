package com.example.hrm_pyrll.data;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class AttendanceData {

    public static final int SHIFT_START_HOUR = 8;
    public static final int SHIFT_START_MINUTE = 0;
    public static final int SHIFT_END_HOUR = 17;
    public static final int SHIFT_END_MINUTE = 0;

    private static final AttendanceData INSTANCE = new AttendanceData();

    private final List<TimeRecord> timeRecords = new ArrayList<>();
    private final List<LeaveRequest> leaveRequests = new ArrayList<>();
    private final List<LateRecord> lateRecords = new ArrayList<>();
    private int nextId = 1;

    private AttendanceData() {
        loadSampleData();
    }

    public static AttendanceData getInstance() {
        return INSTANCE;
    }

    private void loadSampleData() {
        timeRecords.clear();
        leaveRequests.clear();
        lateRecords.clear();
    }

    public static int toMinutes(int hour, int minute) {
        return hour * 60 + minute;
    }

    public static int getShiftStartMinutes() {
        return toMinutes(SHIFT_START_HOUR, SHIFT_START_MINUTE);
    }

    public static int getShiftEndMinutes() {
        return toMinutes(SHIFT_END_HOUR, SHIFT_END_MINUTE);
    }

    public static int calculateLateMinutes(int timeInMinutes) {
        if (timeInMinutes <= 0) {
            return 0;
        }
        int shiftStart = getShiftStartMinutes();
        int shiftEnd = getShiftEndMinutes();
        if (timeInMinutes <= shiftStart) {
            return 0;
        }
        if (timeInMinutes >= shiftEnd) {
            return 0;
        }
        return timeInMinutes - shiftStart;
    }

    public static int calculateOvertimeMinutes(int timeOutMinutes) {
        if (timeOutMinutes <= 0) {
            return 0;
        }
        int shiftEnd = getShiftEndMinutes();
        if (timeOutMinutes <= shiftEnd) {
            return 0;
        }
        return timeOutMinutes - shiftEnd;
    }

    public static String formatTime(int minutes) {
        int hour = minutes / 60;
        int minute = minutes % 60;
        boolean pm = hour >= 12;
        int displayHour = hour % 12;
        if (displayHour == 0) {
            displayHour = 12;
        }
        return String.format(Locale.getDefault(), "%d:%02d %s", displayHour, minute, pm ? "PM" : "AM");
    }

    public static String todayDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    public static String formatDisplayDate(String isoDate) {
        try {
            SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat output = new SimpleDateFormat("MMMM d, yyyy", Locale.getDefault());
            Date parsed = input.parse(isoDate);
            return parsed != null ? output.format(parsed) : isoDate;
        } catch (Exception e) {
            return isoDate;
        }
    }

    public static String formatTodayLong() {
        return new SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(new Date());
    }

    public static String formatDateTime(String isoDate, int timeMinutes) {
        if (timeMinutes < 0) {
            return formatDisplayDate(isoDate) + " · " + "—";
        }
        return formatDisplayDate(isoDate) + " · " + formatTime(timeMinutes);
    }

    public TimeRecord recordTimeIn(String employeeId, int timeInMinutes) {
        String date = todayDate();
        int lateMinutes = calculateLateMinutes(timeInMinutes);
        String recordId = "tr" + nextId++;

        TimeRecord record = new TimeRecord(recordId, employeeId, date, timeInMinutes, -1, lateMinutes);
        timeRecords.add(record);

        if (lateMinutes > 0) {
            PayrollEmployee employee = PayrollData.getInstance().getEmployeeById(employeeId);
            String name = employee != null ? employee.name : "Employee";
            lateRecords.add(new LateRecord(
                    "lt" + nextId++,
                    employeeId,
                    name,
                    date,
                    timeInMinutes,
                    lateMinutes,
                    ApprovalStatus.APPROVED
            ));
        }

        return record;
    }

    public TimeRecord recordTimeOut(String employeeId, int timeOutMinutes) {
        String date = todayDate();
        for (int i = timeRecords.size() - 1; i >= 0; i--) {
            TimeRecord record = timeRecords.get(i);
            if (record.employeeId.equals(employeeId)
                    && record.date.equals(date)
                    && record.timeOutMinutes < 0) {
                record.timeOutMinutes = timeOutMinutes;
                record.overtimeMinutes = calculateOvertimeMinutes(timeOutMinutes);
                record.lateMinutes = calculateLateMinutes(record.timeInMinutes);
                return record;
            }
        }
        return null;
    }

    public LeaveRequest submitLeaveRequest(String employeeId, String employeeName,
                                           String date, int days, String reason) {
        LeaveRequest request = new LeaveRequest(
                "lv" + nextId++,
                employeeId,
                employeeName,
                date,
                days,
                reason,
                ApprovalStatus.APPROVED
        );
        leaveRequests.add(request);
        markAbsentDays(employeeId, date, days);
        return request;
    }

    public void recordAdminOnLeave(String employeeId, String employeeName) {
        String date = todayDate();
        if (!hasActiveLeaveForDate(employeeId, date)) {
            leaveRequests.add(new LeaveRequest(
                    "lv" + nextId++,
                    employeeId,
                    employeeName,
                    date,
                    1,
                    "Marked on leave by admin",
                    ApprovalStatus.APPROVED
            ));
        }
        ensureAbsentRecord(employeeId, date);
    }

    public void approveLeave(String leaveId) {
        for (LeaveRequest request : leaveRequests) {
            if (request.id.equals(leaveId)) {
                request.status = ApprovalStatus.APPROVED;
                return;
            }
        }
    }

    public void rejectLeave(String leaveId) {
        for (LeaveRequest request : leaveRequests) {
            if (request.id.equals(leaveId)) {
                request.status = ApprovalStatus.REJECTED;
                return;
            }
        }
    }

    public void approveLate(String lateId) {
        for (LateRecord record : lateRecords) {
            if (record.id.equals(lateId)) {
                record.status = ApprovalStatus.APPROVED;
                return;
            }
        }
    }

    public void rejectLate(String lateId) {
        for (LateRecord record : lateRecords) {
            if (record.id.equals(lateId)) {
                record.status = ApprovalStatus.REJECTED;
                return;
            }
        }
    }

    public int getApprovedLeaveDays(String employeeId) {
        Set<String> leaveDates = new HashSet<>();
        int total = 0;
        for (LeaveRequest request : leaveRequests) {
            if (request.employeeId.equals(employeeId)
                    && request.status != ApprovalStatus.REJECTED) {
                total += request.days;
                leaveDates.add(request.date);
            }
        }
        for (TimeRecord record : timeRecords) {
            if (record.employeeId.equals(employeeId)
                    && isAbsentRecord(record)
                    && !leaveDates.contains(record.date)) {
                total += 1;
            }
        }
        return total;
    }

    public int getApprovedLateMinutes(String employeeId) {
        int total = 0;
        for (TimeRecord record : timeRecords) {
            if (record.employeeId.equals(employeeId) && !isLateRejected(record)) {
                int late = calculateLateMinutes(record.timeInMinutes);
                if (late > 0) {
                    total += late;
                }
            }
        }
        return total;
    }

    public int getOvertimeMinutesForPayroll(String employeeId) {
        int total = 0;
        for (TimeRecord record : timeRecords) {
            if (record.employeeId.equals(employeeId) && record.timeOutMinutes >= 0) {
                total += calculateOvertimeMinutes(record.timeOutMinutes);
            }
        }
        return total;
    }

    private boolean isAbsentRecord(TimeRecord record) {
        return record.timeInMinutes <= 0 && record.timeOutMinutes <= 0;
    }

    private boolean hasActiveLeaveForDate(String employeeId, String date) {
        for (LeaveRequest request : leaveRequests) {
            if (request.employeeId.equals(employeeId)
                    && request.date.equals(date)
                    && request.status != ApprovalStatus.REJECTED) {
                return true;
            }
        }
        return false;
    }

    private void markAbsentDays(String employeeId, String startDate, int days) {
        ensureAbsentRecord(employeeId, startDate);
    }

    private void ensureAbsentRecord(String employeeId, String date) {
        for (TimeRecord record : timeRecords) {
            if (record.employeeId.equals(employeeId) && record.date.equals(date)) {
                return;
            }
        }
        timeRecords.add(new TimeRecord("tr" + nextId++, employeeId, date, 0, 0, 0));
    }

    private boolean isLateRejected(TimeRecord record) {
        for (LateRecord late : lateRecords) {
            if (late.employeeId.equals(record.employeeId)
                    && late.date.equals(record.date)
                    && late.timeInMinutes == record.timeInMinutes
                    && late.status == ApprovalStatus.REJECTED) {
                return true;
            }
        }
        return false;
    }

    public List<TimeRecord> getRecordsForEmployee(String employeeId) {
        List<TimeRecord> result = new ArrayList<>();
        for (TimeRecord record : timeRecords) {
            if (record.employeeId.equals(employeeId)) {
                result.add(record);
            }
        }
        sortRecordsByDateDesc(result);
        return result;
    }

    public List<TimeRecord> getRecentRecordsForEmployee(String employeeId, int limit) {
        List<TimeRecord> records = getRecordsForEmployee(employeeId);
        if (records.size() <= limit) {
            return records;
        }
        return new ArrayList<>(records.subList(0, limit));
    }

    private void sortRecordsByDateDesc(List<TimeRecord> records) {
        Collections.sort(records, new Comparator<TimeRecord>() {
            @Override
            public int compare(TimeRecord left, TimeRecord right) {
                return right.date.compareTo(left.date);
            }
        });
    }

    public TimeRecord getTodayRecord(String employeeId) {
        String today = todayDate();
        for (int i = timeRecords.size() - 1; i >= 0; i--) {
            TimeRecord record = timeRecords.get(i);
            if (record.employeeId.equals(employeeId) && record.date.equals(today)) {
                return record;
            }
        }
        return null;
    }

    public List<LeaveRequest> getLeaveRequests() {
        return new ArrayList<>(leaveRequests);
    }

    public List<LateRecord> getLateRecords() {
        return new ArrayList<>(lateRecords);
    }

    public List<LeaveRequest> getPendingLeaveRequests() {
        List<LeaveRequest> pending = new ArrayList<>();
        for (LeaveRequest request : leaveRequests) {
            if (request.status == ApprovalStatus.PENDING) {
                pending.add(request);
            }
        }
        return pending;
    }

    public List<LateRecord> getPendingLateRecords() {
        List<LateRecord> pending = new ArrayList<>();
        for (LateRecord record : lateRecords) {
            if (record.status == ApprovalStatus.PENDING) {
                pending.add(record);
            }
        }
        return pending;
    }

    public int getPendingApprovalCount() {
        return getPendingLeaveRequests().size() + getPendingLateRecords().size();
    }

    public void resetToDefaults() {
        nextId = 1;
        loadSampleData();
    }
}
