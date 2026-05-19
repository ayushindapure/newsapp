package com.example.newsapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.newsapp.db.AppDatabase;
import com.example.newsapp.model.User;
import com.google.android.material.textfield.TextInputEditText;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SignUpActivity extends AppCompatActivity {

    private TextInputEditText etFullName, etUsername, etPassword, etConfirm;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        etFullName = findViewById(R.id.et_fullname);
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        etConfirm  = findViewById(R.id.et_confirm_password);

        Button btnSignUp  = findViewById(R.id.btn_signup);
        TextView tvLogin  = findViewById(R.id.tv_goto_login);

        btnSignUp.setOnClickListener(v -> attemptSignUp());
        tvLogin.setOnClickListener(v -> finish()); // go back to login
    }

    private void attemptSignUp() {
        String fullName  = getText(etFullName);
        String username  = getText(etUsername);
        String password  = getText(etPassword);
        String confirm   = getText(etConfirm);

        // ── Validation ───────────────────────────────────────────────────
        if (fullName.isEmpty() || username.isEmpty()
                || password.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }
        if (username.length() < 3) {
            Toast.makeText(this, "Username must be at least 3 characters", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.equals(confirm)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        // ── Check duplicate username then insert ─────────────────────────
        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            boolean taken = db.userDao().findByUsername(username) != null;

            runOnUiThread(() -> {
                if (taken) {
                    Toast.makeText(this,
                            "Username already taken", Toast.LENGTH_SHORT).show();
                } else {
                    executor.execute(() -> {
                        db.userDao().insert(new User(fullName, username, password));
                        runOnUiThread(() -> {
                            Toast.makeText(this,
                                    "Account created! Please log in.",
                                    Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(this, LoginActivity.class));
                            finish();
                        });
                    });
                }
            });
        });
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}