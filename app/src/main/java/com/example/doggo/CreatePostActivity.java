package com.example.doggo;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.example.doggo.models.UserProfile;
import com.example.doggo.models.WalkPost;
import com.example.doggo.viewmodels.UserViewModel;
import com.example.doggo.viewmodels.WalkPostFormViewModel;

public class CreatePostActivity extends AppCompatActivity {

    private EditText etTitle;
    private EditText etDogName;
    private EditText etWalkTime;
    private EditText etGeneralArea;
    private EditText etExactAddress;
    private EditText etNotes;
    private TextView tvError;
    private ProgressBar progressBar;
    private Button btnPublish;
    private Button btnCancel;

    private WalkPostFormViewModel formViewModel;
    private UserViewModel userViewModel;
    private String ownerDisplayName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_post);

        initViews();

        formViewModel = new ViewModelProvider(this).get(WalkPostFormViewModel.class);
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        observeState();
        setListeners();

        userViewModel.loadUserProfile();
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etDogName = findViewById(R.id.etDogName);
        etWalkTime = findViewById(R.id.etWalkTime);
        etGeneralArea = findViewById(R.id.etGeneralArea);
        etExactAddress = findViewById(R.id.etExactAddress);
        etNotes = findViewById(R.id.etNotes);
        tvError = findViewById(R.id.tvError);
        progressBar = findViewById(R.id.progressBar);
        btnPublish = findViewById(R.id.btnPublish);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void observeState() {
        userViewModel.getUserProfile().observe(this, new Observer<UserProfile>() {
            @Override
            public void onChanged(UserProfile profile) {
                if (profile != null && profile.getFullName() != null) {
                    ownerDisplayName = profile.getFullName();
                }
            }
        });

        formViewModel.getIsUpdating().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean updating) {
                boolean busy = Boolean.TRUE.equals(updating);
                progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
                btnPublish.setEnabled(!busy);
                btnCancel.setEnabled(!busy);
            }
        });

        formViewModel.getErrorMessage().observe(this, new Observer<String>() {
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

        formViewModel.getOperationSuccess().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean success) {
                if (Boolean.TRUE.equals(success)) {
                    finish();
                }
            }
        });
    }

    private void setListeners() {
        btnPublish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String uid = userViewModel.getCurrentUid();
                String ownerName = !ownerDisplayName.isEmpty()
                        ? ownerDisplayName
                        : getString(R.string.role_owner);

                WalkPost post = new WalkPost(
                        uid != null ? uid : "",
                        ownerName,
                        etDogName.getText().toString().trim(),
                        etTitle.getText().toString().trim(),
                        etWalkTime.getText().toString().trim(),
                        etGeneralArea.getText().toString().trim(),
                        etExactAddress.getText().toString().trim(),
                        etNotes.getText().toString().trim(),
                        getString(R.string.default_eta_placeholder)
                );
                formViewModel.addWalkPost(post);
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}
