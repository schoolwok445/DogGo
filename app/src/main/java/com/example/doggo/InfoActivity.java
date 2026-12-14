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

public class InfoActivity extends AppCompatActivity {

    public static final String EXTRA_EDIT = "edit";

    private TextView tvTitle;
    private EditText etName;
    private EditText etPhone;
    private EditText etBirthDate;
    private EditText etArea;
    private RadioGroup rgRole;
    private TextView tvError;
    private ProgressBar progressBar;
    private Button btnSave;

    private UserViewModel viewModel;
    private boolean editMode;
    private boolean filled;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_info);

        editMode = getIntent().getBooleanExtra(EXTRA_EDIT, false);
        filled = savedInstanceState != null;

        initViews();
        if (editMode) {
            tvTitle.setText(R.string.title_edit_info);
        }

        viewModel = new ViewModelProvider(this).get(UserViewModel.class);
        observeData();
        setListeners();

        if (editMode && savedInstanceState == null) {
            viewModel.loadUser();
        }
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tvTitle);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etBirthDate = findViewById(R.id.etBirthDate);
        etArea = findViewById(R.id.etArea);
        rgRole = findViewById(R.id.rgRole);
        tvError = findViewById(R.id.tvError);
        progressBar = findViewById(R.id.progressBar);
        btnSave = findViewById(R.id.btnSave);
    }

    private void observeData() {
        viewModel.getIsUpdating().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean updating) {
                boolean busy = Boolean.TRUE.equals(updating);
                progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
                btnSave.setEnabled(!busy);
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
                if (editMode && !filled && user != null) {
                    filled = true;
                    etName.setText(user.getName());
                    etPhone.setText(user.getPhone());
                    etBirthDate.setText(user.getBirthDate());
                    etArea.setText(user.getArea());
                    if (User.ROLE_WALKER.equals(user.getRole())) {
                        rgRole.check(R.id.rbWalker);
                    } else if (User.ROLE_BOTH.equals(user.getRole())) {
                        rgRole.check(R.id.rbBoth);
                    } else {
                        rgRole.check(R.id.rbOwner);
                    }
                }
            }
        });

        viewModel.getSaved().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean isSaved) {
                if (Boolean.TRUE.equals(isSaved)) {
                    UserViewModel.initActiveRole(getSelectedRole());
                    if (editMode) {
                        finish();
                    } else {
                        Intent intent = new Intent(InfoActivity.this, HomeActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                }
            }
        });
    }

    private void setListeners() {
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewModel.saveUser(
                        etName.getText().toString(),
                        etPhone.getText().toString(),
                        etBirthDate.getText().toString(),
                        etArea.getText().toString(),
                        getSelectedRole()
                );
            }
        });
    }

    private String getSelectedRole() {
        int id = rgRole.getCheckedRadioButtonId();
        if (id == R.id.rbWalker) {
            return User.ROLE_WALKER;
        }
        if (id == R.id.rbBoth) {
            return User.ROLE_BOTH;
        }
        return User.ROLE_OWNER;
    }
}
