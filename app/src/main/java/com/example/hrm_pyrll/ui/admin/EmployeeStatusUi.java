package com.example.hrm_pyrll.ui.admin;

import android.content.Context;
import android.widget.TextView;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.data.EmployeeStatus;
import com.google.android.material.button.MaterialButton;

public final class EmployeeStatusUi {

    private EmployeeStatusUi() {
    }

    public static void bindStatusBadge(Context context, TextView statusView, EmployeeStatus status) {
        statusView.setText(getStatusLabel(context, status));
        switch (status) {
            case ACTIVE:
                statusView.setBackgroundResource(R.drawable.bg_status_active);
                statusView.setTextColor(0xFF4CAF50);
                break;
            case INACTIVE:
                statusView.setBackgroundResource(R.drawable.bg_status_inactive);
                statusView.setTextColor(0xFF757575);
                break;
            case ON_LEAVE:
            default:
                statusView.setBackgroundResource(R.drawable.bg_status_pending);
                statusView.setTextColor(0xFFFF8C00);
                break;
        }
    }

    public static void highlightStatusButton(MaterialButton active, MaterialButton inactive,
                                             MaterialButton onLeave, EmployeeStatus selected) {
        resetButton(active);
        resetButton(inactive);
        resetButton(onLeave);

        MaterialButton chosen;
        int bgColor;
        switch (selected) {
            case INACTIVE:
                chosen = inactive;
                bgColor = 0xFFEEEEEE;
                break;
            case ON_LEAVE:
                chosen = onLeave;
                bgColor = 0xFFFFF3E0;
                break;
            case ACTIVE:
            default:
                chosen = active;
                bgColor = 0xFFE8F5E9;
                break;
        }
        chosen.setBackgroundColor(bgColor);
    }

    private static void resetButton(MaterialButton button) {
        button.setBackgroundColor(0x00000000);
    }

    public static String getStatusLabel(Context context, EmployeeStatus status) {
        switch (status) {
            case INACTIVE:
                return context.getString(R.string.status_inactive);
            case ON_LEAVE:
                return context.getString(R.string.status_on_leave);
            case ACTIVE:
            default:
                return context.getString(R.string.status_active);
        }
    }
}
