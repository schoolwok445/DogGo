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

public class EditPostActivity extends AppCompatActivity {

    public static final String EXTRA_POST = "post";

    private EditText etTitle;
    private EditText etDogName;
    private EditText etTime;
    private EditText etArea;
    private EditText etAddress;
    private EditText etNotes;
    private TextView tvError;
    private ProgressBar progressBar;
    private Button btnSave;
    private Button btnDelete;
    private Button btnCancel;

    private PostViewModel viewModel;
    private Post post;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_post);

        post = readPost();
        if (post == null) {
            finish();
            return;
        }

        initViews();
        if (savedInstanceState == null) {
            etTitle.setText(post.getTitle());
            etDogName.setText(post.getDogName());
            etTime.setText(post.getWalkTime());
            etArea.setText(post.getArea());
            etAddress.setText(post.getAddress());
            etNotes.setText(post.getNotes());
        }

        viewModel = new ViewModelProvider(this).get(PostViewModel.class);
        observeData();
        setListeners();
    }

    @SuppressWarnings("deprecation")
    private Post readPost() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return getIntent().getSerializableExtra(EXTRA_POST, Post.class);
        }
        return (Post) getIntent().getSerializableExtra(EXTRA_POST);
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etDogName = findViewById(R.id.etDogName);
        etTime = findViewById(R.id.etTime);
        etArea = findViewById(R.id.etArea);
        etAddress = findViewById(R.id.etAddress);
        etNotes = findViewById(R.id.etNotes);
        tvError = findViewById(R.id.tvError);
        progressBar = findViewById(R.id.progressBar);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void observeData() {
        viewModel.getIsUpdating().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean updating) {
                boolean busy = Boolean.TRUE.equals(updating);
                progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
                btnSave.setEnabled(!busy);
                btnDelete.setEnabled(!busy);
                btnCancel.setEnabled(!busy);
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

        viewModel.getSaved().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean saved) {
                if (Boolean.TRUE.equals(saved)) {
                    finish();
                }
            }
        });
    }

    private void setListeners() {
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Post updated = new Post(
                        post.getOwnerUid(),
                        post.getOwnerName(),
                        etDogName.getText().toString().trim(),
                        etTitle.getText().toString().trim(),
                        etTime.getText().toString().trim(),
                        etArea.getText().toString().trim(),
                        etAddress.getText().toString().trim(),
                        etNotes.getText().toString().trim(),
                        post.getEta() != null ? post.getEta() : getString(R.string.label_default_eta)
                );
                updated.setId(post.getId());
                viewModel.updatePost(updated);
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewModel.deletePost(post.getId());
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
