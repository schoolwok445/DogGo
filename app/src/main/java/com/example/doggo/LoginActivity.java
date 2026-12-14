package com.example.doggo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;
    private Button btnLogin;
    private Button btnSignUp;
    private TextView tvError;
    private ProgressBar progressBar;

    private UserViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initViews();
        viewModel = new ViewModelProvider(this).get(UserViewModel.class);
        observeData();
        setListeners();

        viewModel.checkCurrentUser();
    }

    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnSignUp = findViewById(R.id.btnSignUp);
        tvError = findViewById(R.id.tvError);
        progressBar = findViewById(R.id.progressBar);
    }

    private void observeData() {
        viewModel.getIsUpdating().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean updating) {
                boolean busy = Boolean.TRUE.equals(updating);
                progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
                btnLogin.setEnabled(!busy);
                btnSignUp.setEnabled(!busy);
            }
        });

        viewModel.getErrorMessage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String message) {
                if (message == null || message.isEmpty()) {
                    tvError.setVisibility(View.GONE);
                } else {
                    tvError.setText(message);
                    tvError.setVisibility(View.VISIBLE);
                }
            }
        });

        viewModel.getNextScreen().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String target) {
                if (UserViewModel.NAV_HOME.equals(target)) {
                    User user = viewModel.getUser().getValue();
                    if (user != null) {
                        UserViewModel.initActiveRole(user.getRole());
                    }
                    Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else if (UserViewModel.NAV_INFO.equals(target)) {
                    Intent intent = new Intent(LoginActivity.this, InfoActivity.class);
                    startActivity(intent);
                    finish();
                }
            }
        });
    }

    private void setListeners() {
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewModel.signIn(
                        etEmail.getText().toString(),
                        etPassword.getText().toString()
                );
            }
        });

        btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
                startActivity(intent);
            }
        });
    }
}
