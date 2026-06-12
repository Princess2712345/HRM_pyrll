package com.example.hrm_pyrll.ui.admin.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.data.AttendanceData;
import com.example.hrm_pyrll.data.PayrollData;
import com.example.hrm_pyrll.data.TimeRecord;
import com.example.hrm_pyrll.ui.admin.AdminDashboardActivity;
import com.example.hrm_pyrll.ui.admin.AdminUiHelper;

import java.util.List;

public class TimeAttendanceFragment extends Fragment {

    private static final int RECENT_RECORD_LIMIT = 3;

    private AttendanceData attendanceData;
    private LinearLayout attendanceList;
    private LayoutInflater inflater;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        this.inflater = inflater;
        return inflater.inflate(R.layout.fragment_time_attendance, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        attendanceData = AttendanceData.getInstance();
        AdminUiHelper.bindHeaderWithBack(this, view, R.string.time_attendance_title, R.string.time_attendance_subtitle);

        attendanceList = view.findViewById(R.id.time_attendance_list);
        renderList();
    }

    @Override
    public void onResume() {
        super.onResume();
        renderList();
    }

    private void renderList() {
        attendanceList.removeAllViews();
        List<PayrollData.EmployeeProfile> profiles = PayrollData.getInstance().getProfiles();

        for (PayrollData.EmployeeProfile profile : profiles) {
            View item = inflater.inflate(R.layout.item_time_attendance_row, attendanceList, false);
            TextView name = item.findViewById(R.id.tv_employee_name);
            TextView role = item.findViewById(R.id.tv_employee_role);
            TextView btnViewRecords = item.findViewById(R.id.btn_view_records);
            LinearLayout recordsContainer = item.findViewById(R.id.records_container);

            name.setText(profile.name);
            role.setText(profile.role);
            bindPulledRecords(profile.id, recordsContainer);

            btnViewRecords.setOnClickListener(v -> {
                EmployeeTimeRecordsFragment fragment = EmployeeTimeRecordsFragment.newInstance(
                        profile.id, profile.name);
                ((AdminDashboardActivity) requireActivity()).openScreen(fragment);
            });

            item.setOnClickListener(v -> btnViewRecords.performClick());

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
            attendanceList.addView(item, params);
        }
    }

    private void bindPulledRecords(String employeeId, LinearLayout container) {
        container.removeAllViews();
        List<TimeRecord> records = attendanceData.getRecentRecordsForEmployee(
                employeeId, RECENT_RECORD_LIMIT);

        if (records.isEmpty()) {
            TextView empty = new TextView(requireContext());
            empty.setText(R.string.no_pulled_records);
            empty.setTextColor(getResources().getColor(R.color.text_muted, null));
            empty.setTextSize(11f);
            container.addView(empty);
            return;
        }

        for (TimeRecord record : records) {
            View line = inflater.inflate(R.layout.item_time_punch_line, container, false);
            TextView date = line.findViewById(R.id.tv_punch_date);
            TextView timeIn = line.findViewById(R.id.tv_time_in);
            TextView timeOut = line.findViewById(R.id.tv_time_out);
            TextView status = line.findViewById(R.id.tv_punch_status);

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
                timeOut.setVisibility(View.VISIBLE);
                if (record.timeOutMinutes >= 0) {
                    timeOut.setText(getString(
                            R.string.emp_time_out_recorded,
                            AttendanceData.formatDateTime(record.date, record.timeOutMinutes)
                    ));
                } else {
                    timeOut.setText(R.string.emp_time_out_pending);
                }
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

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = (int) (6 * getResources().getDisplayMetrics().density);
            container.addView(line, params);
        }
    }

}
