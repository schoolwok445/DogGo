package com.example.doggo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvName;
    private TextView tvRole;
    private TextView tvEmail;
    private TextView tvPhone;
    private TextView tvBirthDate;
    private TextView tvArea;
    private TextView tvError;
    private ProgressBar progressBar;
    private Button btnOwnerMode;
    private Button btnWalkerMode;
    private Button btnEditProfile;
    private Button btnLogout;
    private Button btnNavHome;
    private Button btnNavRequests;
    private Button btnNavParks;

    private UserViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initViews();
        viewModel = new ViewModelProvider(this).get(UserViewModel.class);
        observeData();
        setListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateRoleButtons();
        viewModel.loadUser();
    }

    private void initViews() {
        tvName = findViewById(R.id.tvName);
        tvRole = findViewById(R.id.tvRole);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvBirthDate = findViewById(R.id.tvBirthDate);
        tvArea = findViewById(R.id.tvArea);
        tvError = findViewById(R.id.tvError);
        progressBar = findViewById(R.id.progressBar);
        btnOwnerMode = findViewById(R.id.btnOwnerMode);
        btnWalkerMode = findViewById(R.id.btnWalkerMode);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnLogout = findViewById(R.id.btnLogout);
        btnNavHome = findViewById(R.id.btnNavHome);
        btnNavRequests = findViewById(R.id.btnNavRequests);
        btnNavParks = findViewById(R.id.btnNavParks);
    }

    private void observeData() {
        viewModel.getIsUpdating().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean updating) {
                progressBar.setVisibility(Boolean.TRUE.equals(updating) ? View.VISIBLE : View.GONE);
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

        viewModel.getUser().observe(this, new Observer<User>() {
            @Override
            public void onChanged(User user) {
                displayUser(user);
            }
        });
    }

    private void displayUser(User user) {
        String email = viewModel.getCurrentEmail();
        tvEmail.setText("אימייל: " + (email != null ? email : "-"));
        if (user == null) {
            return;
        }
        tvName.setText(user.getName());
        tvRole.setText("תפקיד: " + formatRole(user.getRole()));
        tvPhone.setText("טלפון: " + user.getPhone());
        tvBirthDate.setText("תאריך לידה: " + user.getBirthDate());
        tvArea.setText("אזור כללי: " + user.getArea());
    }

    private String formatRole(String role) {
        if (User.ROLE_WALKER.equals(role)) {
            return getString(R.string.role_walker);
        }
        if (User.ROLE_BOTH.equals(role)) {
            return getString(R.string.role_both);
        }
        return getString(R.string.role_owner);
    }

    private void updateRoleButtons() {
        boolean owner = User.ROLE_OWNER.equals(UserViewModel.getActiveRole());
        btnOwnerMode.setBackgroundTintList(ContextCompat.getColorStateList(
                this, owner ? R.color.primary : R.color.text_secondary));
        btnWalkerMode.setBackgroundTintList(ContextCompat.getColorStateList(
                this, owner ? R.color.text_secondary : R.color.primary));
    }

    private void setListeners() {
        btnOwnerMode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UserViewModel.setActiveRole(User.ROLE_OWNER);
                updateRoleButtons();
            }
        });

        btnWalkerMode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UserViewModel.setActiveRole(User.ROLE_WALKER);
                updateRoleButtons();
            }
        });

        btnEditProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileActivity.this, InfoActivity.class);
                intent.putExtra(InfoActivity.EXTRA_EDIT, true);
                startActivity(intent);
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewModel.signOut();
                Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        btnNavHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTab(HomeActivity.class);
            }
        });

        btnNavRequests.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTab(RequestsActivity.class);
            }
        });

        btnNavParks.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTab(ParksActivity.class);
            }
        });
    }

    private void openTab(Class<?> target) {
        Intent intent = new Intent(this, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
    }
}
