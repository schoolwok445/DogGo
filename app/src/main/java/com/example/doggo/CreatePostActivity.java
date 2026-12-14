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

public class CreatePostActivity extends AppCompatActivity {

    private EditText etTitle;
    private EditText etDogName;
    private EditText etTime;
    private EditText etArea;
    private EditText etAddress;
    private EditText etNotes;
    private TextView tvError;
    private ProgressBar progressBar;
    private Button btnSave;
    private Button btnCancel;

    private PostViewModel postViewModel;
    private UserViewModel userViewModel;
    private String ownerName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_post);

        initViews();
        postViewModel = new ViewModelProvider(this).get(PostViewModel.class);
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        observeData();
        setListeners();

        userViewModel.loadUser();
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
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void observeData() {
        userViewModel.getUser().observe(this, new Observer<User>() {
            @Override
            public void onChanged(User user) {
                if (user != null && user.getName() != null) {
                    ownerName = user.getName();
                }
            }
        });

        postViewModel.getIsUpdating().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean updating) {
                boolean busy = Boolean.TRUE.equals(updating);
                progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
                btnSave.setEnabled(!busy);
                btnCancel.setEnabled(!busy);
            }
        });

        postViewModel.getErrorMessage().observe(this, new Observer<String>() {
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

        postViewModel.getSaved().observe(this, new Observer<Boolean>() {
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
                String uid = userViewModel.getCurrentUid();
                String name = !ownerName.isEmpty() ? ownerName : getString(R.string.role_owner);
                Post post = new Post(
                        uid != null ? uid : "",
                        name,
                        etDogName.getText().toString().trim(),
                        etTitle.getText().toString().trim(),
                        etTime.getText().toString().trim(),
                        etArea.getText().toString().trim(),
                        etAddress.getText().toString().trim(),
                        etNotes.getText().toString().trim(),
                        getString(R.string.label_default_eta)
                );
                postViewModel.addPost(post);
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
