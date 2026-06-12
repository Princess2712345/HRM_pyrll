package com.example.hrm_pyrll.data;

import android.content.Context;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class PayrollData {

    public static final double DEFAULT_MONTHLY_SALARY = 20000;

    private static final PayrollData INSTANCE = new PayrollData();

    private final List<EmployeeProfile> profiles = new ArrayList<>();
    private final Set<String> selectedIds = new HashSet<>();
    private final Map<String, ProcessedPayslip> processedPayslips = new HashMap<>();
    private final List<PayrollRunRecord> payrollHistory = new ArrayList<>();
    private String currentPeriod = "June 2026";
    private Context appContext;

    private PayrollData() {
        loadSampleEmployees();
    }

    public static PayrollData getInstance() {
        return INSTANCE;
    }

    public synchronized void init(Context context) {
        if (appContext != null) {
            return;
        }
        appContext = context.getApplicationContext();
        restoreFromStorage();
    }

    private void loadSampleEmployees() {
        profiles.clear();
        selectedIds.clear();
    }

    private void restoreFromStorage() {
        if (appContext == null) {
            return;
        }
        PayrollStorage.Snapshot snapshot = PayrollStorage.load(appContext);
        profiles.clear();
        profiles.addAll(snapshot.profiles);
        selectedIds.clear();
        selectedIds.addAll(snapshot.selectedIds);
        processedPayslips.clear();
        processedPayslips.putAll(snapshot.processedPayslips);
        payrollHistory.clear();
        payrollHistory.addAll(snapshot.payrollHistory);
        currentPeriod = snapshot.currentPeriod;
    }

    private void persist() {
        if (appContext != null) {
            PayrollStorage.save(appContext, this);
        }
    }

    public String getCurrentPeriod() {
        return currentPeriod;
    }

    public EmployeeProfile getProfileById(String employeeId) {
        for (EmployeeProfile profile : profiles) {
            if (profile.id.equals(employeeId)) {
                return profile;
            }
        }
        return null;
    }

    public PayrollEmployee getEmployeeById(String employeeId) {
        EmployeeProfile profile = getProfileById(employeeId);
        return profile != null ? toPayrollEmployee(profile) : null;
    }

    public List<PayrollEmployee> getAllEmployees() {
        List<PayrollEmployee> employees = new ArrayList<>();
        for (EmployeeProfile profile : profiles) {
            employees.add(toPayrollEmployee(profile));
        }
        return employees;
    }

    public List<PayrollEmployee> getSelectedEmployees() {
        List<PayrollEmployee> selected = new ArrayList<>();
        for (EmployeeProfile profile : profiles) {
            if (selectedIds.contains(profile.id)) {
                selected.add(toPayrollEmployee(profile));
            }
        }
        return selected;
    }

    private PayrollEmployee toPayrollEmployee(EmployeeProfile profile) {
        AttendanceData attendance = AttendanceData.getInstance();
        return new PayrollEmployee(
                profile.id,
                profile.name,
                profile.role,
                profile.initials,
                profile.monthlySalary,
                attendance.getApprovedLeaveDays(profile.id),
                attendance.getApprovedLateMinutes(profile.id),
                attendance.getOvertimeMinutesForPayroll(profile.id)
        );
    }

    public void updateEmployeeStatus(String employeeId, EmployeeStatus status) {
        EmployeeProfile profile = getProfileById(employeeId);
        if (profile == null) {
            return;
        }
        profile.status = status;
        if (status == EmployeeStatus.ACTIVE) {
            selectedIds.add(employeeId);
        } else {
            selectedIds.remove(employeeId);
        }
        persist();
    }

    public boolean isSelected(String employeeId) {
        return selectedIds.contains(employeeId);
    }

    public void setSelected(String employeeId, boolean selected) {
        if (selected) {
            selectedIds.add(employeeId);
        } else {
            selectedIds.remove(employeeId);
        }
        persist();
    }

    public void selectAll() {
        selectedIds.clear();
        for (EmployeeProfile profile : profiles) {
            if (profile.status == EmployeeStatus.ACTIVE) {
                selectedIds.add(profile.id);
            }
        }
        persist();
    }

    public void deselectAll() {
        selectedIds.clear();
        persist();
    }

    public PayrollCalculator.PayrollSummary getCurrentSummary() {
        return PayrollCalculator.calculate(getSelectedEmployees());
    }

    public List<EmployeeProfile> getProfiles() {
        return new ArrayList<>(profiles);
    }

    public List<PayrollRunRecord> getPayrollHistory() {
        return new ArrayList<>(payrollHistory);
    }

    public void resetToDefaults() {
        loadSampleEmployees();
        processedPayslips.clear();
        payrollHistory.clear();
        currentPeriod = "June 2026";
        if (appContext != null) {
            PayrollStorage.clear(appContext);
        }
    }

    public void setCurrentPeriod(String period) {
        if (period != null && !period.trim().isEmpty()) {
            currentPeriod = period.trim();
            persist();
        }
    }

    public void processPayroll(String period) {
        setCurrentPeriod(period);
        processedPayslips.clear();
        long processedAt = System.currentTimeMillis();
        PayrollCalculator.PayrollSummary summary = getCurrentSummary();
        for (PayrollEmployee employee : getSelectedEmployees()) {
            ProcessedPayslip slip = new ProcessedPayslip(
                    employee.id,
                    currentPeriod,
                    employee.monthlySalary,
                    PayrollCalculator.leaveDeduction(employee),
                    PayrollCalculator.lateDeduction(employee),
                    PayrollCalculator.overtimePay(employee),
                    PayrollCalculator.taxDeduction(employee),
                    PayrollCalculator.netPay(employee),
                    processedAt
            );
            processedPayslips.put(employee.id, slip);
        }
        payrollHistory.add(0, new PayrollRunRecord(
                currentPeriod,
                summary.netPay,
                summary.employeeCount,
                processedAt
        ));
        persist();
    }

    public boolean hasProcessedPayroll() {
        return !processedPayslips.isEmpty();
    }

    public ProcessedPayslip getProcessedPayslip(String employeeId) {
        return processedPayslips.get(employeeId);
    }

    public double getProcessedPayrollTotal() {
        double total = 0;
        for (ProcessedPayslip slip : processedPayslips.values()) {
            total += slip.netPay;
        }
        return total;
    }

    public void ensureProfileExists(String employeeId, String name, String email) {
        if (employeeId == null || getProfileById(employeeId) != null) {
            return;
        }
        addProfile(employeeId, name, email);
    }

    public String addEmployeeFromRegistration(String name, String email) {
        String id = nextEmployeeId();
        addProfile(id, name, email);
        return id;
    }

    private void addProfile(String id, String name, String email) {
        String trimmedName = name.trim();
        String normalizedEmail = email != null ? email.trim().toLowerCase(Locale.ROOT) : "";
        String role = normalizedEmail.isEmpty()
                ? "Registered Employee"
                : "Registered · " + normalizedEmail;
        EmployeeProfile profile = new EmployeeProfile(
                id,
                trimmedName,
                role,
                buildInitials(trimmedName),
                normalizedEmail,
                DEFAULT_MONTHLY_SALARY,
                EmployeeStatus.ACTIVE
        );
        profiles.add(profile);
        selectedIds.add(id);
        persist();
    }

    private String nextEmployeeId() {
        int max = 0;
        for (EmployeeProfile profile : profiles) {
            if (profile.id.startsWith("emp")) {
                try {
                    max = Math.max(max, Integer.parseInt(profile.id.substring(3)));
                } catch (NumberFormatException ignored) {
                    // Skip non-numeric employee ids.
                }
            }
        }
        return "emp" + (max + 1);
    }

    private static String buildInitials(String name) {
        String[] parts = name.split("\\s+");
        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase(Locale.ROOT);
        }
        if (parts.length == 1 && !parts[0].isEmpty()) {
            String part = parts[0];
            return part.length() >= 2
                    ? part.substring(0, 2).toUpperCase(Locale.ROOT)
                    : part.toUpperCase(Locale.ROOT);
        }
        return "??";
    }

    List<EmployeeProfile> getProfilesInternal() {
        return profiles;
    }

    Set<String> getSelectedIdsInternal() {
        return selectedIds;
    }

    Map<String, ProcessedPayslip> getProcessedPayslipsInternal() {
        return processedPayslips;
    }

    List<PayrollRunRecord> getPayrollHistoryInternal() {
        return payrollHistory;
    }

    public static class EmployeeProfile {
        public final String id;
        public final String name;
        public final String role;
        public final String initials;
        public final String email;
        public final double monthlySalary;
        public EmployeeStatus status;

        public EmployeeProfile(String id, String name, String role, String initials, String email,
                               double monthlySalary, EmployeeStatus status) {
            this.id = id;
            this.name = name;
            this.role = role;
            this.initials = initials;
            this.email = email;
            this.monthlySalary = monthlySalary;
            this.status = status;
        }
    }

    public static class PayrollRunRecord {
        public final String period;
        public final double netPay;
        public final int employeeCount;
        public final long processedAtMillis;

        public PayrollRunRecord(String period, double netPay, int employeeCount, long processedAtMillis) {
            this.period = period;
            this.netPay = netPay;
            this.employeeCount = employeeCount;
            this.processedAtMillis = processedAtMillis;
        }
    }
}
