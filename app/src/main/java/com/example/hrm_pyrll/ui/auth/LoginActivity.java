package com.example.hrm_pyrll.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.data.AuthRepository;
import com.example.hrm_pyrll.data.SessionManager;
import com.example.hrm_pyrll.data.UserAccount;
import com.example.hrm_pyrll.data.UserRole;
import com.example.hrm_pyrll.ui.admin.AdminDashboardActivity;
import com.example.hrm_pyrll.ui.employee.EmployeeDashboardActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;

public class LoginActivity extends AppCompatActivity {

    private boolean passwordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        AuthRepository.getInstance().init(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText etEmail = findViewById(R.id.et_email);
        EditText etPassword = findViewById(R.id.et_password);
        MaterialButtonToggleGroup roleToggle = findViewById(R.id.role_toggle);
        MaterialButton btnRoleEmployee = findViewById(R.id.btn_role_employee);

        String registeredEmail = getIntent().getStringExtra(RegisterActivity.EXTRA_REGISTERED_EMAIL);
        if (registeredEmail != null && !registeredEmail.isEmpty()) {
            etEmail.setText(registeredEmail);
        }
        if (btnRoleEmployee != null) {
            btnRoleEmployee.setChecked(true);
        }

        ImageButton btnTogglePassword = findViewById(R.id.btn_toggle_password);
        MaterialButton btnLogin = findViewById(R.id.btn_login);
        TextView tvSignupLink = findViewById(R.id.tv_signup_link);
        TextView tvForgotPassword = findViewById(R.id.tv_forgot_password);
        SwitchCompat switchRemember = findViewById(R.id.switch_remember);

        btnTogglePassword.setOnClickListener(v -> togglePassword(etPassword, btnTogglePassword));

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();
            UserRole selectedRole = getSelectedRole();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, R.string.login_missing_fields, Toast.LENGTH_SHORT).show();
                return;
            }

            AuthRepository authRepository = AuthRepository.getInstance();
            UserAccount account = authRepository.authenticate(email, password, selectedRole);
            if (account == null) {
                UserAccount existing = authRepository.findByEmailAndPassword(email, password);
                if (existing != null && existing.role != selectedRole) {
                    Toast.makeText(this, R.string.login_wrong_account_type, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, R.string.login_invalid_credentials, Toast.LENGTH_SHORT).show();
                }
                return;
            }

            if (switchRemember.isChecked()) {
                // Placeholder for future session persistence.
            }

            SessionManager.login(account);
            Toast.makeText(this, R.string.login_success, Toast.LENGTH_SHORT).show();

            if (account.role == UserRole.ADMIN) {
                startActivity(new Intent(this, AdminDashboardActivity.class));
            } else {
                startActivity(new Intent(this, EmployeeDashboardActivity.class));
            }
            finish();
        });

        tvSignupLink.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            finish();
        });

        tvForgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(this, ForgotPasswordActivity.class));
            finish();
        });
    }

    private UserRole getSelectedRole() {
        MaterialButton btnRoleAdmin = findViewById(R.id.btn_role_admin);
        if (btnRoleAdmin != null && btnRoleAdmin.isChecked()) {
            return UserRole.ADMIN;
        }
        return UserRole.EMPLOYEE;
    }

    private void togglePassword(EditText etPassword, ImageButton btnTogglePassword) {
        passwordVisible = !passwordVisible;
        etPassword.setInputType(passwordVisible
                ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        etPassword.setSelection(etPassword.getText().length());
        btnTogglePassword.setImageResource(passwordVisible ? R.drawable.ic_eye_off : R.drawable.ic_eye);
    }
}
