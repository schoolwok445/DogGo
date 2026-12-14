package com.example.doggo;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.example.doggo.models.UserProfile;
import com.example.doggo.viewmodels.UserViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.navigation.NavigationBarView;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvFullName;
    private TextView tvRoleBadge;
    private TextView tvEmail;
    private TextView tvPhone;
    private TextView tvDateOfBirth;
    private TextView tvGeneralArea;
    private TextView tvError;
    private ProgressBar progressBar;
    private MaterialButtonToggleGroup toggleActiveRole;
    private Button btnEditProfile;
    private Button btnSignOut;
    private BottomNavigationView bottomNav;

    private UserViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initViews();

        viewModel = new ViewModelProvider(this).get(UserViewModel.class);

        observeState();
        setListeners();
        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.setSelectedItemId(R.id.nav_profile);
        syncActiveRoleToggle();
        viewModel.loadUserProfile();
    }

    private void initViews() {
        tvFullName = findViewById(R.id.tvFullName);
        tvRoleBadge = findViewById(R.id.tvRoleBadge);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvDateOfBirth = findViewById(R.id.tvDateOfBirth);
        tvGeneralArea = findViewById(R.id.tvGeneralArea);
        tvError = findViewById(R.id.tvError);
        progressBar = findViewById(R.id.progressBar);
        toggleActiveRole = findViewById(R.id.toggleActiveRole);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnSignOut = findViewById(R.id.btnSignOut);
        bottomNav = findViewById(R.id.bottomNav);
    }

    private void observeState() {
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

        viewModel.getUserProfile().observe(this, new Observer<UserProfile>() {
            @Override
            public void onChanged(UserProfile profile) {
                displayProfile(profile);
            }
        });
    }

    private void displayProfile(UserProfile profile) {
        String email = viewModel.getCurrentEmail();
        tvEmail.setText(getString(R.string.profile_email_label) + ": " + (email != null ? email : "-"));

        if (profile == null) {
            return;
        }
        tvFullName.setText(profile.getFullName());
        tvRoleBadge.setText(getString(R.string.profile_role_label) + ": " + formatRoleLabel(profile.getRole()));
        tvPhone.setText(getString(R.string.profile_phone_label) + ": " + profile.getPhone());
        tvDateOfBirth.setText(getString(R.string.profile_dob_label) + ": " + profile.getDateOfBirth());
        tvGeneralArea.setText(getString(R.string.profile_area_label) + ": " + profile.getGeneralArea());
    }

    private String formatRoleLabel(String role) {
        if (UserProfile.ROLE_WALKER.equals(role)) {
            return getString(R.string.role_walker);
        }
        if (UserProfile.ROLE_BOTH.equals(role)) {
            return getString(R.string.role_both);
        }
        return getString(R.string.role_owner);
    }

    private void syncActiveRoleToggle() {
        String activeRole = UserViewModel.getActiveRole();
        if (UserProfile.ROLE_WALKER.equals(activeRole)) {
            toggleActiveRole.check(R.id.btnRoleWalker);
        } else {
            toggleActiveRole.check(R.id.btnRoleOwner);
        }
    }

    private void setListeners() {
        toggleActiveRole.addOnButtonCheckedListener(new MaterialButtonToggleGroup.OnButtonCheckedListener() {
            @Override
            public void onButtonChecked(MaterialButtonToggleGroup group, int checkedId, boolean isChecked) {
                if (!isChecked) {
                    return;
                }
                if (checkedId == R.id.btnRoleWalker) {
                    UserViewModel.setActiveRole(UserProfile.ROLE_WALKER);
                } else if (checkedId == R.id.btnRoleOwner) {
                    UserViewModel.setActiveRole(UserProfile.ROLE_OWNER);
                }
            }
        });

        btnEditProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileActivity.this, InfoFillingActivity.class);
                intent.putExtra(InfoFillingActivity.EXTRA_EDIT_MODE, true);
                startActivity(intent);
            }
        });

        btnSignOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewModel.signOut();
                Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_profile) {
                    return true;
                }
                Class<?> target = null;
                if (id == R.id.nav_feed) {
                    target = HomeActivity.class;
                } else if (id == R.id.nav_requests) {
                    target = RequestsActivity.class;
                } else if (id == R.id.nav_parks) {
                    target = DogParksActivity.class;
                }
                if (target != null) {
                    Intent intent = new Intent(ProfileActivity.this, target);
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(intent);
                    return true;
                }
                return false;
            }
        });
    }
}
