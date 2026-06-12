package com.example.hrm_pyrll.data;

import android.content.Context;

public final class AppDataReset {

    private AppDataReset() {
    }

    public static void resetAll(Context context) {
        SessionManager.logout();
        AuthRepository.getInstance().init(context);
        AuthRepository.getInstance().resetToDefaults();
        PayrollData.getInstance().resetToDefaults();
        AttendanceData.getInstance().resetToDefaults();
        TaxSettings.getInstance().resetToDefaults();
    }
}
