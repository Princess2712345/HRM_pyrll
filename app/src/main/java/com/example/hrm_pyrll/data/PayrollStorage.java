package com.example.hrm_pyrll.data;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class PayrollStorage {

    private static final String PREFS_NAME = "hrm_payroll";
    private static final String KEY_PROFILES = "employee_profiles";
    private static final String KEY_SELECTED = "selected_ids";
    private static final String KEY_PERIOD = "current_period";
    private static final String KEY_PAYSLIPS = "processed_payslips";
    private static final String KEY_HISTORY = "payroll_history";

    private PayrollStorage() {
    }

    static void save(Context context, PayrollData data) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
        editor.putString(KEY_PROFILES, encodeProfiles(data.getProfilesInternal()));
        editor.putString(KEY_SELECTED, encodeStringList(new ArrayList<>(data.getSelectedIdsInternal())));
        editor.putString(KEY_PERIOD, data.getCurrentPeriod());
        editor.putString(KEY_PAYSLIPS, encodePayslips(data.getProcessedPayslipsInternal()));
        editor.putString(KEY_HISTORY, encodeHistory(data.getPayrollHistoryInternal()));
        editor.apply();
    }

    static Snapshot load(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Snapshot snapshot = new Snapshot();
        snapshot.profiles = decodeProfiles(prefs.getString(KEY_PROFILES, "[]"));
        snapshot.selectedIds = decodeStringList(prefs.getString(KEY_SELECTED, "[]"));
        snapshot.currentPeriod = prefs.getString(KEY_PERIOD, "June 2026");
        snapshot.processedPayslips = decodePayslips(prefs.getString(KEY_PAYSLIPS, "{}"));
        snapshot.payrollHistory = decodeHistory(prefs.getString(KEY_HISTORY, "[]"));
        return snapshot;
    }

    static void clear(Context context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().apply();
    }

    static final class Snapshot {
        List<PayrollData.EmployeeProfile> profiles = new ArrayList<>();
        List<String> selectedIds = new ArrayList<>();
        String currentPeriod = "June 2026";
        Map<String, ProcessedPayslip> processedPayslips = new HashMap<>();
        List<PayrollData.PayrollRunRecord> payrollHistory = new ArrayList<>();
    }

    private static String encodeProfiles(List<PayrollData.EmployeeProfile> profiles) {
        JSONArray array = new JSONArray();
        for (PayrollData.EmployeeProfile profile : profiles) {
            JSONObject object = new JSONObject();
            try {
                object.put("id", profile.id);
                object.put("name", profile.name);
                object.put("role", profile.role);
                object.put("initials", profile.initials);
                object.put("email", profile.email);
                object.put("salary", profile.monthlySalary);
                object.put("status", profile.status.name());
                array.put(object);
            } catch (JSONException ignored) {
                // Skip malformed profile.
            }
        }
        return array.toString();
    }

    private static List<PayrollData.EmployeeProfile> decodeProfiles(String raw) {
        List<PayrollData.EmployeeProfile> profiles = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.getJSONObject(i);
                profiles.add(new PayrollData.EmployeeProfile(
                        object.getString("id"),
                        object.getString("name"),
                        object.getString("role"),
                        object.getString("initials"),
                        object.optString("email", ""),
                        object.getDouble("salary"),
                        EmployeeStatus.valueOf(object.getString("status"))
                ));
            }
        } catch (JSONException | IllegalArgumentException ignored) {
            // Ignore corrupted storage.
        }
        return profiles;
    }

    private static String encodeStringList(List<String> values) {
        JSONArray array = new JSONArray();
        for (String value : values) {
            array.put(value);
        }
        return array.toString();
    }

    private static List<String> decodeStringList(String raw) {
        List<String> values = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                values.add(array.getString(i));
            }
        } catch (JSONException ignored) {
            // Ignore corrupted storage.
        }
        return values;
    }

    private static String encodePayslips(Map<String, ProcessedPayslip> payslips) {
        JSONArray array = new JSONArray();
        for (ProcessedPayslip slip : payslips.values()) {
            JSONObject object = new JSONObject();
            try {
                object.put("employeeId", slip.employeeId);
                object.put("period", slip.period);
                object.put("grossPay", slip.grossPay);
                object.put("leaveDeduction", slip.leaveDeduction);
                object.put("lateDeduction", slip.lateDeduction);
                object.put("overtimePay", slip.overtimePay);
                object.put("taxDeduction", slip.taxDeduction);
                object.put("netPay", slip.netPay);
                object.put("processedAtMillis", slip.processedAtMillis);
                array.put(object);
            } catch (JSONException ignored) {
                // Skip malformed payslip.
            }
        }
        return array.toString();
    }

    private static Map<String, ProcessedPayslip> decodePayslips(String raw) {
        Map<String, ProcessedPayslip> payslips = new HashMap<>();
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.getJSONObject(i);
                ProcessedPayslip slip = new ProcessedPayslip(
                        object.getString("employeeId"),
                        object.getString("period"),
                        object.getDouble("grossPay"),
                        object.getDouble("leaveDeduction"),
                        object.getDouble("lateDeduction"),
                        object.getDouble("overtimePay"),
                        object.getDouble("taxDeduction"),
                        object.getDouble("netPay"),
                        object.getLong("processedAtMillis")
                );
                payslips.put(slip.employeeId, slip);
            }
        } catch (JSONException ignored) {
            // Ignore corrupted storage.
        }
        return payslips;
    }

    private static String encodeHistory(List<PayrollData.PayrollRunRecord> history) {
        JSONArray array = new JSONArray();
        for (PayrollData.PayrollRunRecord record : history) {
            JSONObject object = new JSONObject();
            try {
                object.put("period", record.period);
                object.put("netPay", record.netPay);
                object.put("employeeCount", record.employeeCount);
                object.put("processedAtMillis", record.processedAtMillis);
                array.put(object);
            } catch (JSONException ignored) {
                // Skip malformed history entry.
            }
        }
        return array.toString();
    }

    private static List<PayrollData.PayrollRunRecord> decodeHistory(String raw) {
        List<PayrollData.PayrollRunRecord> history = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.getJSONObject(i);
                history.add(new PayrollData.PayrollRunRecord(
                        object.getString("period"),
                        object.getDouble("netPay"),
                        object.getInt("employeeCount"),
                        object.getLong("processedAtMillis")
                ));
            }
        } catch (JSONException ignored) {
            // Ignore corrupted storage.
        }
        return history;
    }
}
