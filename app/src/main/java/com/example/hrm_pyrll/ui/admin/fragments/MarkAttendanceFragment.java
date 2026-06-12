package com.example.hrm_pyrll.ui.admin.fragments;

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
import com.example.hrm_pyrll.ui.admin.AdminUiHelper;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class MarkAttendanceFragment extends Fragment {

    private final List<AttendanceRow> rows = new ArrayList<>();
    private TextView tvPresentCount;
    private TextView tvAbsentCount;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_mark_attendance, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        AdminUiHelper.bindHeaderWithBack(this, view, R.string.mark_attendance_title, R.string.mark_attendance_subtitle);

        tvPresentCount = view.findViewById(R.id.tv_present_count);
        tvAbsentCount = view.findViewById(R.id.tv_absent_count);
        TextView tvTotalCount = view.findViewById(R.id.tv_total_count);
        LinearLayout attendanceList = view.findViewById(R.id.attendance_list);
        MaterialButton btnSave = view.findViewById(R.id.btn_save_attendance);
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        rows.clear();
        rows.add(new AttendanceRow("Shahidul Islam", "Operations"));
        rows.add(new AttendanceRow("John Reyes", "Finance"));
        rows.add(new AttendanceRow("Maria Santos", "HR"));
        rows.add(new AttendanceRow("David Chen", "Technology"));
        rows.add(new AttendanceRow("Anna Lopez", "Operations"));
        tvTotalCount.setText(String.valueOf(rows.size()));

        for (AttendanceRow row : rows) {
            View item = inflater.inflate(R.layout.item_attendance_row, attendanceList, false);
            TextView name = item.findViewById(R.id.tv_attendance_name);
            TextView dept = item.findViewById(R.id.tv_attendance_dept);
            MaterialButton btnPresent = item.findViewById(R.id.btn_present);
            MaterialButton btnAbsent = item.findViewById(R.id.btn_absent);

            name.setText(row.name);
            dept.setText(row.department);

            btnPresent.setOnClickListener(v -> {
                row.status = AttendanceStatus.PRESENT;
                updateCounts();
                highlightSelection(btnPresent, btnAbsent, true);
            });
            btnAbsent.setOnClickListener(v -> {
                row.status = AttendanceStatus.ABSENT;
                updateCounts();
                highlightSelection(btnPresent, btnAbsent, false);
            });

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
            attendanceList.addView(item, params);
        }

        updateCounts();
        btnSave.setOnClickListener(v -> {
            Toast.makeText(requireContext(), R.string.attendance_saved, Toast.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().popBackStack();
        });
    }

    private void updateCounts() {
        int present = 0;
        int absent = 0;
        for (AttendanceRow row : rows) {
            if (row.status == AttendanceStatus.PRESENT) {
                present++;
            } else if (row.status == AttendanceStatus.ABSENT) {
                absent++;
            }
        }
        tvPresentCount.setText(String.valueOf(present));
        tvAbsentCount.setText(String.valueOf(absent));
    }

    private void highlightSelection(MaterialButton present, MaterialButton absent, boolean isPresent) {
        if (isPresent) {
            present.setBackgroundColor(0xFFE8F5E9);
            absent.setBackgroundColor(0x00000000);
        } else {
            absent.setBackgroundColor(0xFFFFEBEE);
            present.setBackgroundColor(0x00000000);
        }
    }

    private enum AttendanceStatus { NONE, PRESENT, ABSENT }

    private static class AttendanceRow {
        final String name;
        final String department;
        AttendanceStatus status = AttendanceStatus.NONE;

        AttendanceRow(String name, String department) {
            this.name = name;
            this.department = department;
        }
    }
}
