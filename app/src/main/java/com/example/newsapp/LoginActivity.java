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

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etPassword;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // If already logged in, skip straight to Home
        SessionManager session = new SessionManager(this);
        if (session.isLoggedIn()) {
            goHome();
            return;
        }

        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        Button btnLogin = findViewById(R.id.btn_login);
        TextView tvSignup = findViewById(R.id.tv_goto_signup);

        btnLogin.setOnClickListener(v -> attemptLogin(session));

        tvSignup.setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class)));
    }

    private void attemptLogin(SessionManager session) {
        String username = etUsername.getText() != null
                ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null
                ? etPassword.getText().toString().trim() : "";

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // Room DB access must be off the main thread
        executor.execute(() -> {
            User user = AppDatabase.getInstance(this)
                    .userDao()
                    .login(username, password);

            runOnUiThread(() -> {
                if (user != null) {
                    session.saveSession(user.id, user.fullName, user.username);
                    goHome();
                } else {
                    Toast.makeText(this,
                            "Invalid username or password", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void goHome() {
        startActivity(new Intent(this, HomeActivity.class));
        finish(); // Remove login from back stack
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}