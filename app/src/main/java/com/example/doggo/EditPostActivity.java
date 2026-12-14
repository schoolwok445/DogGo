package com.example.doggo;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.example.doggo.models.WalkPost;
import com.example.doggo.viewmodels.WalkPostFormViewModel;

public class EditPostActivity extends AppCompatActivity {

    public static final String EXTRA_WALK_POST = "walk_post";

    private EditText etTitle;
    private EditText etDogName;
    private EditText etWalkTime;
    private EditText etGeneralArea;
    private EditText etExactAddress;
    private EditText etNotes;
    private TextView tvError;
    private ProgressBar progressBar;
    private Button btnSaveChanges;
    private Button btnDeletePost;
    private Button btnCancel;

    private WalkPostFormViewModel formViewModel;
    private WalkPost originalPost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_post);

        originalPost = readPostExtra();
        if (originalPost == null) {
            finish();
            return;
        }

        initViews();
        if (savedInstanceState == null) {
            populateFields(originalPost);
        }

        formViewModel = new ViewModelProvider(this).get(WalkPostFormViewModel.class);

        observeState();
        setListeners();
    }

    @SuppressWarnings("deprecation")
    private WalkPost readPostExtra() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return getIntent().getSerializableExtra(EXTRA_WALK_POST, WalkPost.class);
        }
        return (WalkPost) getIntent().getSerializableExtra(EXTRA_WALK_POST);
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
        btnSaveChanges = findViewById(R.id.btnSaveChanges);
        btnDeletePost = findViewById(R.id.btnDeletePost);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void populateFields(WalkPost post) {
        etTitle.setText(post.getTitle());
        etDogName.setText(post.getDogName());
        etWalkTime.setText(post.getWalkTime());
        etGeneralArea.setText(post.getGeneralArea());
        etExactAddress.setText(post.getExactAddress());
        etNotes.setText(post.getNotes());
    }

    private void observeState() {
        formViewModel.getIsUpdating().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean updating) {
                boolean busy = Boolean.TRUE.equals(updating);
                progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
                btnSaveChanges.setEnabled(!busy);
                btnDeletePost.setEnabled(!busy);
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
                    setResult(RESULT_OK);
                    finish();
                }
            }
        });
    }

    private void setListeners() {
        btnSaveChanges.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                WalkPost updated = new WalkPost(
                        originalPost.getOwnerUid(),
                        originalPost.getOwnerName(),
                        etDogName.getText().toString().trim(),
                        etTitle.getText().toString().trim(),
                        etWalkTime.getText().toString().trim(),
                        etGeneralArea.getText().toString().trim(),
                        etExactAddress.getText().toString().trim(),
                        etNotes.getText().toString().trim(),
                        originalPost.getEstimatedEta() != null
                                ? originalPost.getEstimatedEta()
                                : getString(R.string.default_eta_placeholder)
                );
                updated.setId(originalPost.getId());
                formViewModel.updateWalkPost(updated);
            }
        });

        btnDeletePost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                formViewModel.deleteWalkPost(originalPost.getId());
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
