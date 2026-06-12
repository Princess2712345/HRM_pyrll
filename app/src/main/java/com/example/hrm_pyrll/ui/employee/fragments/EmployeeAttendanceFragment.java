package com.example.hrm_pyrll.ui.employee.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.data.AttendanceData;
import com.example.hrm_pyrll.data.PayrollData;
import com.example.hrm_pyrll.data.SessionManager;
import com.example.hrm_pyrll.data.TimeRecord;
import com.example.hrm_pyrll.ui.admin.AdminUiHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.util.Calendar;
import java.util.List;

public class EmployeeAttendanceFragment extends Fragment {

    private LinearLayout recordsContainer;
    private TextView tvTodayDate;
    private TextView tvTodayStatus;
    private LayoutInflater inflater;

    public EmployeeAttendanceFragment() {
        super(R.layout.fragment_employee_attendance);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        inflater = LayoutInflater.from(requireContext());
        AdminUiHelper.bindHeader(view, R.string.emp_nav_attendance, R.string.emp_attendance_subtitle);

        recordsContainer = view.findViewById(R.id.attendance_records);
        tvTodayDate = view.findViewById(R.id.tv_today_date);
        tvTodayStatus = view.findViewById(R.id.tv_today_status);
        MaterialButton btnTimeIn = view.findViewById(R.id.btn_time_in);
        MaterialButton btnTimeOut = view.findViewById(R.id.btn_time_out);
        MaterialButton btnLeave = view.findViewById(R.id.btn_request_leave);

        btnTimeIn.setOnClickListener(v -> showTimePicker(true));
        btnTimeOut.setOnClickListener(v -> showTimePicker(false));
        btnLeave.setOnClickListener(v -> submitLeave());

        refreshScreen();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshScreen();
    }

    private void refreshScreen() {
        tvTodayDate.setText(AttendanceData.formatTodayLong());
        bindTodayStatus();
        renderRecords();
    }

    private void bindTodayStatus() {
        String employeeId = SessionManager.getEmployeeId();
        if (employeeId == null) {
            tvTodayStatus.setText(R.string.emp_no_profile_linked);
            return;
        }

        TimeRecord today = AttendanceData.getInstance().getTodayRecord(employeeId);
        if (today == null) {
            tvTodayStatus.setText(R.string.no_time_record_today);
            return;
        }

        String timeIn = getString(
                R.string.emp_time_in_recorded,
                AttendanceData.formatDateTime(today.date, today.timeInMinutes)
        );
        String timeOut = today.timeOutMinutes >= 0
                ? getString(R.string.emp_time_out_recorded,
                AttendanceData.formatDateTime(today.date, today.timeOutMinutes))
                : getString(R.string.emp_time_out_pending);

        int late = AttendanceData.calculateLateMinutes(today.timeInMinutes);
        int overtime = today.timeOutMinutes >= 0
                ? AttendanceData.calculateOvertimeMinutes(today.timeOutMinutes) : 0;
        String statusLine = "";
        if (late > 0) {
            statusLine = getString(R.string.late_minutes, late);
        } else if (overtime > 0) {
            statusLine = getString(R.string.overtime_minutes, overtime);
        } else if (today.timeOutMinutes >= 0) {
            statusLine = getString(R.string.on_time);
        }

        StringBuilder status = new StringBuilder(timeIn).append("\n").append(timeOut);
        if (!statusLine.isEmpty()) {
            status.append("\n").append(statusLine);
        }
        tvTodayStatus.setText(status);
    }

    private void showTimePicker(boolean isTimeIn) {
        String employeeId = SessionManager.getEmployeeId();
        if (employeeId == null) {
            Toast.makeText(requireContext(), R.string.emp_no_profile_linked, Toast.LENGTH_SHORT).show();
            return;
        }

        Calendar calendar = Calendar.getInstance();
        MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(calendar.get(Calendar.HOUR_OF_DAY))
                .setMinute(calendar.get(Calendar.MINUTE))
                .setTitleText(isTimeIn ? getString(R.string.time_in) : getString(R.string.time_out))
                .build();

        picker.addOnPositiveButtonClickListener(v -> {
            int minutes = AttendanceData.toMinutes(picker.getHour(), picker.getMinute());
            AttendanceData attendanceData = AttendanceData.getInstance();
            if (isTimeIn) {
                TimeRecord record = attendanceData.recordTimeIn(employeeId, minutes);
                String stamped = AttendanceData.formatDateTime(record.date, record.timeInMinutes);
                int late = AttendanceData.calculateLateMinutes(record.timeInMinutes);
                if (late > 0) {
                    Toast.makeText(requireContext(),
                            getString(R.string.emp_time_in_stamped_late, stamped, late)
                                    + "\n" + getString(R.string.late_auto_deducted),
                            Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(requireContext(),
                            getString(R.string.emp_time_in_stamped, stamped),
                            Toast.LENGTH_SHORT).show();
                }
            } else {
                TimeRecord record = attendanceData.recordTimeOut(employeeId, minutes);
                if (record != null) {
                    String stamped = AttendanceData.formatDateTime(record.date, record.timeOutMinutes);
                    int overtime = AttendanceData.calculateOvertimeMinutes(record.timeOutMinutes);
                    if (overtime > 0) {
                        Toast.makeText(requireContext(),
                                getString(R.string.emp_time_out_stamped, stamped)
                                        + "\n" + getString(R.string.overtime_auto_added, overtime),
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(requireContext(),
                                getString(R.string.emp_time_out_stamped, stamped),
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(requireContext(), R.string.record_time_in_first, Toast.LENGTH_SHORT).show();
                }
            }
            refreshScreen();
        });

        picker.show(getParentFragmentManager(), isTimeIn ? "time_in_picker" : "time_out_picker");
    }

    private void renderRecords() {
        recordsContainer.removeAllViews();
        String employeeId = SessionManager.getEmployeeId();
        if (employeeId == null) {
            addMessage(R.string.emp_no_profile_linked);
            return;
        }

        List<TimeRecord> records = AttendanceData.getInstance().getRecordsForEmployee(employeeId);
        if (records.isEmpty()) {
            addMessage(R.string.no_pulled_records);
            return;
        }

        for (TimeRecord record : records) {
            View item = inflater.inflate(R.layout.item_time_punch_line, recordsContainer, false);
            TextView date = item.findViewById(R.id.tv_punch_date);
            TextView timeIn = item.findViewById(R.id.tv_time_in);
            TextView timeOut = item.findViewById(R.id.tv_time_out);
            TextView status = item.findViewById(R.id.tv_punch_status);

            date.setText(AttendanceData.formatDisplayDate(record.date));

            if (record.timeInMinutes <= 0 && record.timeOutMinutes <= 0) {
                timeIn.setText(R.string.absent_no_punch);
                timeOut.setVisibility(View.GONE);
                status.setText(R.string.on_leave_record);
                status.setTextColor(0xFFFF8C00);
            } else {
                timeIn.setText(getString(
                        R.string.emp_time_in_recorded,
                        AttendanceData.formatDateTime(record.date, record.timeInMinutes)
                ));
                if (record.timeOutMinutes >= 0) {
                    timeOut.setVisibility(View.VISIBLE);
                    timeOut.setText(getString(
                            R.string.emp_time_out_recorded,
                            AttendanceData.formatDateTime(record.date, record.timeOutMinutes)
                    ));
                } else {
                    timeOut.setVisibility(View.VISIBLE);
                    timeOut.setText(R.string.emp_time_out_pending);
                }
                bindPunchStatus(status, record);
            }

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = (int) (8 * getResources().getDisplayMetrics().density);
            recordsContainer.addView(item, params);
        }
    }

    private void bindPunchStatus(TextView status, TimeRecord record) {
        int late = AttendanceData.calculateLateMinutes(record.timeInMinutes);
        int overtime = record.timeOutMinutes >= 0
                ? AttendanceData.calculateOvertimeMinutes(record.timeOutMinutes) : 0;
        if (overtime > 0) {
            status.setText(getString(R.string.overtime_minutes, overtime));
            status.setTextColor(0xFF2E7D32);
        } else if (late > 0) {
            status.setText(getString(R.string.late_minutes, late));
            status.setTextColor(0xFFE53935);
        } else {
            status.setText(R.string.on_time);
            status.setTextColor(0xFF4CAF50);
        }
    }

    private void addMessage(int messageRes) {
        TextView message = new TextView(requireContext());
        message.setText(messageRes);
        message.setTextColor(getResources().getColor(R.color.text_muted, null));
        message.setTextSize(12f);
        recordsContainer.addView(message);
    }

    private void submitLeave() {
        String employeeId = SessionManager.getEmployeeId();
        if (employeeId == null || SessionManager.getCurrentUser() == null) {
            Toast.makeText(requireContext(), R.string.emp_no_profile_linked, Toast.LENGTH_SHORT).show();
            return;
        }
        PayrollData.EmployeeProfile profile = PayrollData.getInstance().getProfileById(employeeId);
        String name = profile != null ? profile.name : SessionManager.getCurrentUser().displayName;
        AttendanceData.getInstance().submitLeaveRequest(
                employeeId,
                name,
                AttendanceData.todayDate(),
                1,
                getString(R.string.leave_request_default_reason)
        );
        Toast.makeText(requireContext(), R.string.leave_auto_deducted, Toast.LENGTH_LONG).show();
    }
}
