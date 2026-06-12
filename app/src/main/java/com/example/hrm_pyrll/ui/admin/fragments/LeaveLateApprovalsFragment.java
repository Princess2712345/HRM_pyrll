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
import com.example.hrm_pyrll.data.ApprovalStatus;
import com.example.hrm_pyrll.data.AttendanceData;
import com.example.hrm_pyrll.data.LateRecord;
import com.example.hrm_pyrll.data.LeaveRequest;
import com.example.hrm_pyrll.data.PayrollCalculator;
import com.example.hrm_pyrll.data.PayrollData;
import com.example.hrm_pyrll.data.PayrollEmployee;
import com.example.hrm_pyrll.ui.admin.AdminUiHelper;
import com.google.android.material.button.MaterialButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class LeaveLateApprovalsFragment extends Fragment {

    private AttendanceData attendanceData;
    private LinearLayout leaveList;
    private LinearLayout lateList;
    private TextView tvPendingCount;
    private LayoutInflater inflater;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        this.inflater = inflater;
        return inflater.inflate(R.layout.fragment_leave_late_approvals, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        attendanceData = AttendanceData.getInstance();
        AdminUiHelper.bindHeaderWithBack(this, view, R.string.approvals_title, R.string.approvals_subtitle);

        leaveList = view.findViewById(R.id.leave_approval_list);
        lateList = view.findViewById(R.id.late_approval_list);
        tvPendingCount = view.findViewById(R.id.tv_pending_count);

        renderLists();
    }

    @Override
    public void onResume() {
        super.onResume();
        renderLists();
    }

    private void renderLists() {
        leaveList.removeAllViews();
        lateList.removeAllViews();

        int pending = attendanceData.getPendingApprovalCount();
        tvPendingCount.setText(getString(R.string.pending_approvals_count, pending));

        List<LeaveRequest> leaveRequests = attendanceData.getLeaveRequests();
        if (leaveRequests.isEmpty()) {
            addEmptyMessage(leaveList, R.string.no_leave_requests);
        } else {
            for (LeaveRequest request : leaveRequests) {
                addLeaveItem(request);
            }
        }

        List<LateRecord> lateRecords = attendanceData.getLateRecords();
        if (lateRecords.isEmpty()) {
            addEmptyMessage(lateList, R.string.no_late_records);
        } else {
            for (LateRecord record : lateRecords) {
                addLateItem(record);
            }
        }
    }

    private void addEmptyMessage(LinearLayout container, int messageRes) {
        TextView empty = new TextView(requireContext());
        empty.setText(messageRes);
        empty.setTextColor(getResources().getColor(R.color.text_muted, null));
        empty.setTextSize(12f);
        container.addView(empty);
    }

    private void addLeaveItem(LeaveRequest request) {
        View item = inflater.inflate(R.layout.item_leave_approval, leaveList, false);
        TextView name = item.findViewById(R.id.tv_employee_name);
        TextView details = item.findViewById(R.id.tv_leave_details);
        TextView deduction = item.findViewById(R.id.tv_deduction_preview);
        TextView status = item.findViewById(R.id.tv_status);
        View actions = item.findViewById(R.id.action_buttons);
        MaterialButton approve = item.findViewById(R.id.btn_approve);
        MaterialButton reject = item.findViewById(R.id.btn_reject);

        name.setText(request.employeeName);
        details.setText(getString(
                R.string.leave_request_line,
                request.days,
                request.reason,
                formatShortDate(request.date)
        ));

        PayrollEmployee employee = PayrollData.getInstance().getEmployeeById(request.employeeId);
        if (employee != null) {
            double amount = PayrollCalculator.leaveDeduction(
                    new PayrollEmployee(employee.id, employee.name, employee.role, employee.initials,
                            employee.monthlySalary, request.days, 0, 0));
            deduction.setText(getString(R.string.salary_deduction_preview, PayrollCalculator.formatCurrency(amount)));
        }

        bindStatus(status, request.status, actions, approve, reject,
                () -> {
                    attendanceData.approveLeave(request.id);
                    Toast.makeText(requireContext(), R.string.leave_approved_deducted, Toast.LENGTH_SHORT).show();
                    renderLists();
                },
                () -> {
                    attendanceData.rejectLeave(request.id);
                    Toast.makeText(requireContext(), R.string.leave_rejected, Toast.LENGTH_SHORT).show();
                    renderLists();
                });

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
        leaveList.addView(item, params);
    }

    private void addLateItem(LateRecord record) {
        View item = inflater.inflate(R.layout.item_late_approval, lateList, false);
        TextView name = item.findViewById(R.id.tv_employee_name);
        TextView details = item.findViewById(R.id.tv_late_details);
        TextView deduction = item.findViewById(R.id.tv_deduction_preview);
        TextView status = item.findViewById(R.id.tv_status);
        View actions = item.findViewById(R.id.action_buttons);
        MaterialButton approve = item.findViewById(R.id.btn_approve);
        MaterialButton reject = item.findViewById(R.id.btn_reject);

        name.setText(record.employeeName);
        details.setText(getString(
                R.string.late_record_line,
                AttendanceData.formatTime(record.timeInMinutes),
                record.lateMinutes,
                formatShortDate(record.date)
        ));

        PayrollEmployee employee = PayrollData.getInstance().getEmployeeById(record.employeeId);
        if (employee != null) {
            double amount = PayrollCalculator.lateDeduction(
                    new PayrollEmployee(employee.id, employee.name, employee.role, employee.initials,
                            employee.monthlySalary, 0, record.lateMinutes, 0));
            deduction.setText(getString(R.string.salary_deduction_preview, PayrollCalculator.formatCurrency(amount)));
        }

        bindStatus(status, record.status, actions, approve, reject,
                () -> {
                    attendanceData.approveLate(record.id);
                    Toast.makeText(requireContext(), R.string.late_approved_deducted, Toast.LENGTH_SHORT).show();
                    renderLists();
                },
                () -> {
                    attendanceData.rejectLate(record.id);
                    Toast.makeText(requireContext(), R.string.late_rejected, Toast.LENGTH_SHORT).show();
                    renderLists();
                });

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
        lateList.addView(item, params);
    }

    private void bindStatus(TextView statusView, ApprovalStatus status, View actions,
                            MaterialButton approve, MaterialButton reject,
                            Runnable onApprove, Runnable onReject) {
        if (status == ApprovalStatus.APPROVED) {
            statusView.setText(R.string.status_auto_deducted);
            statusView.setBackgroundResource(R.drawable.bg_status_active);
            statusView.setTextColor(0xFF4CAF50);
            actions.setVisibility(View.GONE);
            return;
        }
        if (status == ApprovalStatus.REJECTED) {
            statusView.setText(R.string.status_rejected);
            statusView.setBackgroundResource(R.drawable.bg_status_absent);
            statusView.setTextColor(0xFFE53935);
            actions.setVisibility(View.GONE);
            return;
        }

        statusView.setText(R.string.status_pending);
        statusView.setBackgroundResource(R.drawable.bg_status_pending);
        statusView.setTextColor(0xFFFF8C00);
        actions.setVisibility(View.VISIBLE);
        approve.setOnClickListener(v -> onApprove.run());
        reject.setOnClickListener(v -> onReject.run());
    }

    private String formatShortDate(String isoDate) {
        try {
            SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat output = new SimpleDateFormat("MMM d", Locale.getDefault());
            return output.format(input.parse(isoDate));
        } catch (ParseException e) {
            return isoDate;
        }
    }
}
