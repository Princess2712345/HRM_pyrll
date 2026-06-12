package com.example.hrm_pyrll.data;

public final class SessionManager {

    private static UserAccount currentUser;

    private SessionManager() {
    }

    public static void login(UserAccount user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }

    public static UserAccount getCurrentUser() {
        return currentUser;
    }

    public static boolean isAdmin() {
        return currentUser != null && currentUser.role == UserRole.ADMIN;
    }

    public static boolean isEmployee() {
        return currentUser != null && currentUser.role == UserRole.EMPLOYEE;
    }

    public static String getEmployeeId() {
        return currentUser != null ? currentUser.employeeId : null;
    }
}
