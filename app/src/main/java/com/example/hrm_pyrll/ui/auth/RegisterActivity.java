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
import com.google.android.material.button.MaterialButton;
public class RegisterActivity extends AppCompatActivity {

    public static final String EXTRA_REGISTERED_EMAIL = "registered_email";

    private boolean passwordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        AuthRepository.getInstance().init(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.register_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText etUserName = findViewById(R.id.et_user_name);
        EditText etEmail = findViewById(R.id.et_email);
        EditText etPassword = findViewById(R.id.et_password);
        ImageButton btnTogglePassword = findViewById(R.id.btn_toggle_password);
        SwitchCompat switchTerms = findViewById(R.id.switch_terms);
        MaterialButton btnSignUp = findViewById(R.id.btn_sign_up);
        TextView tvLoginLink = findViewById(R.id.tv_login_link);

        MaterialButton btnRoleAdmin = findViewById(R.id.btn_role_admin);
        MaterialButton btnRoleEmployee = findViewById(R.id.btn_role_employee);
        if (btnRoleAdmin != null) {
            btnRoleAdmin.setEnabled(false);
            btnRoleAdmin.setAlpha(0.45f);
        }
        if (btnRoleEmployee != null) {
            btnRoleEmployee.setChecked(true);
        }

        btnTogglePassword.setOnClickListener(v -> togglePassword(etPassword, btnTogglePassword));
        tvLoginLink.setOnClickListener(v -> goToLogin(null));

        btnSignUp.setOnClickListener(v -> {
            String userName = etUserName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();

            if (userName.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, R.string.register_missing_fields, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!switchTerms.isChecked()) {
                Toast.makeText(this, R.string.register_accept_terms, Toast.LENGTH_SHORT).show();
                return;
            }

            boolean registered = AuthRepository.getInstance()
                    .registerEmployee(userName, email, password);
            if (!registered) {
                Toast.makeText(this, R.string.register_email_exists, Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, R.string.account_created, Toast.LENGTH_SHORT).show();
            goToLogin(email);
        });
    }

    private void goToLogin(String email) {
        Intent intent = new Intent(this, LoginActivity.class);
        if (email != null && !email.isEmpty()) {
            intent.putExtra(EXTRA_REGISTERED_EMAIL, email);
        }
        startActivity(intent);
        finish();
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
