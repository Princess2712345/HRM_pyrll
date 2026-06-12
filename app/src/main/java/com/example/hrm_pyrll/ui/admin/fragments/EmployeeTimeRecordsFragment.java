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
import com.example.hrm_pyrll.data.ApprovalStatus;
import com.example.hrm_pyrll.data.AttendanceData;
import com.example.hrm_pyrll.data.LateRecord;
import com.example.hrm_pyrll.data.TimeRecord;
import com.example.hrm_pyrll.ui.admin.AdminUiHelper;

import java.util.List;

public class EmployeeTimeRecordsFragment extends Fragment {

    private static final String ARG_EMPLOYEE_ID = "employee_id";
    private static final String ARG_EMPLOYEE_NAME = "employee_name";

    public static EmployeeTimeRecordsFragment newInstance(String employeeId, String employeeName) {
        EmployeeTimeRecordsFragment fragment = new EmployeeTimeRecordsFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EMPLOYEE_ID, employeeId);
        args.putString(ARG_EMPLOYEE_NAME, employeeName);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_employee_time_records, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        AdminUiHelper.bindHeaderWithBack(this, view, R.string.time_records_title, R.string.time_records_subtitle);

        Bundle args = getArguments();
        String employeeId = args != null ? args.getString(ARG_EMPLOYEE_ID, "") : "";
        String employeeName = args != null ? args.getString(ARG_EMPLOYEE_NAME, "") : "";

        TextView tvName = view.findViewById(R.id.tv_employee_name);
        LinearLayout recordList = view.findViewById(R.id.time_record_list);
        tvName.setText(employeeName);

        AttendanceData attendanceData = AttendanceData.getInstance();
        List<TimeRecord> records = attendanceData.getRecordsForEmployee(employeeId);
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        if (records.isEmpty()) {
            TextView empty = new TextView(requireContext());
            empty.setText(R.string.no_time_records);
            empty.setTextColor(getResources().getColor(R.color.text_muted, null));
            recordList.addView(empty);
            return;
        }

        for (TimeRecord record : records) {
            View item = inflater.inflate(R.layout.item_time_record, recordList, false);
            TextView date = item.findViewById(R.id.tv_record_date);
            TextView timeInOut = item.findViewById(R.id.tv_time_in_out);
            TextView lateStatus = item.findViewById(R.id.tv_late_status);

            date.setText(AttendanceData.formatDisplayDate(record.date));
            String timeOut = record.timeOutMinutes >= 0
                    ? AttendanceData.formatDateTime(record.date, record.timeOutMinutes)
                    : getString(R.string.not_recorded);
            timeInOut.setText(getString(
                    R.string.time_in_out_line,
                    AttendanceData.formatDateTime(record.date, record.timeInMinutes),
                    timeOut
            ));

            if (record.lateMinutes > 0) {
                ApprovalStatus status = findLateStatus(attendanceData, employeeId, record);
                lateStatus.setText(getString(R.string.late_record_status, record.lateMinutes, statusLabel(status)));
                lateStatus.setTextColor(0xFFE53935);
            } else {
                lateStatus.setText(R.string.on_time);
                lateStatus.setTextColor(0xFF4CAF50);
            }

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
            recordList.addView(item, params);
        }
    }

    private ApprovalStatus findLateStatus(AttendanceData data, String employeeId, TimeRecord record) {
        for (LateRecord late : data.getLateRecords()) {
            if (late.employeeId.equals(employeeId)
                    && late.date.equals(record.date)
                    && late.timeInMinutes == record.timeInMinutes) {
                return late.status;
            }
        }
        return ApprovalStatus.PENDING;
    }

    private String statusLabel(ApprovalStatus status) {
        if (status == ApprovalStatus.APPROVED) {
            return getString(R.string.status_approved);
        }
        if (status == ApprovalStatus.REJECTED) {
            return getString(R.string.status_rejected);
        }
        return getString(R.string.status_pending);
    }

}
