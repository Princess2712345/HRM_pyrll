package com.example.hrm_pyrll.data;

import android.content.Context;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class AuthRepository {

    private static final AuthRepository INSTANCE = new AuthRepository();
    private static final Set<String> PRESET_EMAILS = new HashSet<>();

    static {
        PRESET_EMAILS.add("admin@hrm.com");
        PRESET_EMAILS.add("shahidulislam231@gmail.com");
    }

    private final List<UserAccount> accounts = new ArrayList<>();
    private Context appContext;

    private AuthRepository() {
        loadDefaultAccounts();
    }

    public static AuthRepository getInstance() {
        return INSTANCE;
    }

    public synchronized void init(Context context) {
        if (appContext != null) {
            return;
        }
        appContext = context.getApplicationContext();
        PayrollData.getInstance().init(context);
        restoreRegisteredAccounts();
    }

    private void loadDefaultAccounts() {
        accounts.clear();
        accounts.add(new UserAccount(
                "admin@hrm.com", "admin123", "System Admin", UserRole.ADMIN, null));
        accounts.add(new UserAccount(
                "shahidulislam231@gmail.com", "admin123", "Shahidul Islam", UserRole.ADMIN, null));
    }

    private void restoreRegisteredAccounts() {
        if (appContext == null) {
            return;
        }
        PayrollData payrollData = PayrollData.getInstance();
        for (UserAccount stored : AccountStorage.load(appContext)) {
            if (findByEmail(stored.email) != null) {
                continue;
            }
            if (stored.employeeId != null) {
                payrollData.ensureProfileExists(
                        stored.employeeId, stored.displayName, stored.email);
            }
            accounts.add(stored);
        }
    }

    public UserAccount authenticate(String email, String password, UserRole selectedRole) {
        String normalizedEmail = email.trim().toLowerCase();
        String normalizedPassword = password.trim();
        for (int i = 0; i < accounts.size(); i++) {
            UserAccount account = accounts.get(i);
            if (account.email.equals(normalizedEmail)
                    && account.password.equals(normalizedPassword)
                    && account.role == selectedRole) {
                if (account.role == UserRole.EMPLOYEE && account.employeeId == null) {
                    account = linkEmployeeProfile(account);
                    accounts.set(i, account);
                    persistRegisteredAccounts();
                }
                return account;
            }
        }
        return null;
    }

    public UserAccount findByEmailAndPassword(String email, String password) {
        String normalizedEmail = email.trim().toLowerCase();
        String normalizedPassword = password.trim();
        for (UserAccount account : accounts) {
            if (account.email.equals(normalizedEmail)
                    && account.password.equals(normalizedPassword)) {
                return account;
            }
        }
        return null;
    }

    private UserAccount linkEmployeeProfile(UserAccount account) {
        String employeeId = PayrollData.getInstance()
                .addEmployeeFromRegistration(account.displayName, account.email);
        return new UserAccount(
                account.email,
                account.password,
                account.displayName,
                account.role,
                employeeId
        );
    }

    public boolean registerEmployee(String name, String email, String password) {
        String normalizedEmail = email.trim().toLowerCase();
        String normalizedPassword = password.trim();
        if (normalizedEmail.isEmpty() || normalizedPassword.isEmpty() || name.isEmpty()) {
            return false;
        }
        if (findByEmail(normalizedEmail) != null) {
            return false;
        }
        String employeeId = PayrollData.getInstance()
                .addEmployeeFromRegistration(name, normalizedEmail);
        accounts.add(new UserAccount(
                normalizedEmail, normalizedPassword, name, UserRole.EMPLOYEE, employeeId));
        persistRegisteredAccounts();
        return true;
    }

    private UserAccount findByEmail(String email) {
        for (UserAccount account : accounts) {
            if (account.email.equals(email)) {
                return account;
            }
        }
        return null;
    }

    private void persistRegisteredAccounts() {
        if (appContext == null) {
            return;
        }
        List<UserAccount> registered = new ArrayList<>();
        for (UserAccount account : accounts) {
            if (account.role == UserRole.EMPLOYEE && !PRESET_EMAILS.contains(account.email)) {
                registered.add(account);
            }
        }
        AccountStorage.save(appContext, registered);
    }

    public synchronized void resetToDefaults() {
        loadDefaultAccounts();
        if (appContext != null) {
            AccountStorage.clear(appContext);
        }
    }

    public List<UserAccount> getAdminAccounts() {
        List<UserAccount> admins = new ArrayList<>();
        for (UserAccount account : accounts) {
            if (account.role == UserRole.ADMIN) {
                admins.add(account);
            }
        }
        return admins;
    }
}
