package com.example.doggo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.example.doggo.models.UserProfile;
import com.example.doggo.viewmodels.UserViewModel;

public class InfoFillingActivity extends AppCompatActivity {

    public static final String EXTRA_EDIT_MODE = "edit_mode";

    private TextView tvInfoTitle;
    private EditText etFullName;
    private EditText etPhone;
    private EditText etDateOfBirth;
    private EditText etGeneralArea;
    private RadioGroup rgRole;
    private TextView tvError;
    private ProgressBar progressBar;
    private Button btnSaveProfile;

    private UserViewModel viewModel;
    private boolean editMode;
    private boolean fieldsPopulated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_info_filling);

        editMode = getIntent().getBooleanExtra(EXTRA_EDIT_MODE, false);
        fieldsPopulated = savedInstanceState != null;

        initViews();

        if (editMode) {
            tvInfoTitle.setText(R.string.info_edit_title);
        }

        viewModel = new ViewModelProvider(this).get(UserViewModel.class);

        observeState();
        setListeners();

        if (editMode && savedInstanceState == null) {
            viewModel.loadUserProfile();
        }
    }

    private void initViews() {
        tvInfoTitle = findViewById(R.id.tvInfoTitle);
        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        etDateOfBirth = findViewById(R.id.etDateOfBirth);
        etGeneralArea = findViewById(R.id.etGeneralArea);
        rgRole = findViewById(R.id.rgRole);
        tvError = findViewById(R.id.tvError);
        progressBar = findViewById(R.id.progressBar);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
    }

    private void observeState() {
        viewModel.getIsUpdating().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean updating) {
                boolean busy = Boolean.TRUE.equals(updating);
                progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
                btnSaveProfile.setEnabled(!busy);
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
                if (editMode && !fieldsPopulated && profile != null) {
                    fieldsPopulated = true;
                    etFullName.setText(profile.getFullName());
                    etPhone.setText(profile.getPhone());
                    etDateOfBirth.setText(profile.getDateOfBirth());
                    etGeneralArea.setText(profile.getGeneralArea());
                    if (UserProfile.ROLE_WALKER.equals(profile.getRole())) {
                        rgRole.check(R.id.rbWalker);
                    } else if (UserProfile.ROLE_BOTH.equals(profile.getRole())) {
                        rgRole.check(R.id.rbBoth);
                    } else {
                        rgRole.check(R.id.rbOwner);
                    }
                }
            }
        });

        viewModel.getProfileSaved().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean saved) {
                if (Boolean.TRUE.equals(saved)) {
                    UserViewModel.initActiveRole(getSelectedRole());
                    if (editMode) {
                        finish();
                    } else {
                        Intent intent = new Intent(InfoFillingActivity.this, HomeActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                }
            }
        });
    }

    private void setListeners() {
        btnSaveProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewModel.saveUserProfile(
                        etFullName.getText().toString(),
                        etPhone.getText().toString(),
                        etDateOfBirth.getText().toString(),
                        etGeneralArea.getText().toString(),
                        getSelectedRole()
                );
            }
        });
    }

    private String getSelectedRole() {
        int checkedId = rgRole.getCheckedRadioButtonId();
        if (checkedId == R.id.rbWalker) {
            return UserProfile.ROLE_WALKER;
        }
        if (checkedId == R.id.rbBoth) {
            return UserProfile.ROLE_BOTH;
        }
        return UserProfile.ROLE_OWNER;
    }
}
