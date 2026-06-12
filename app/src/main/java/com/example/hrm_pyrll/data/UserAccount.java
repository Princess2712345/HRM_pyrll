package com.example.hrm_pyrll.data;

public class UserAccount {

    public final String email;
    public final String password;
    public final String displayName;
    public final UserRole role;
    public final String employeeId;

    public UserAccount(String email, String password, String displayName,
                       UserRole role, String employeeId) {
        this.email = email.toLowerCase();
        this.password = password;
        this.displayName = displayName;
        this.role = role;
        this.employeeId = employeeId;
    }
}
