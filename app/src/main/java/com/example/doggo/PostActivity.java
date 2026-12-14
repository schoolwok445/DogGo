package com.example.doggo;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

public class PostActivity extends AppCompatActivity {

    public static final String EXTRA_POST = "post";

    private TextView tvTitle;
    private TextView tvDog;
    private TextView tvOwner;
    private TextView tvTime;
    private TextView tvArea;
    private TextView tvEta;
    private TextView tvNotes;
    private TextView tvRequestSent;
    private Button btnRequest;
    private Button btnEdit;
    private Button btnRequests;

    private UserViewModel userViewModel;
    private Post post;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post);

        post = readPost();
        if (post == null) {
            finish();
            return;
        }

        initViews();
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        displayPost();
        setupButtons();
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
        tvTitle = findViewById(R.id.tvTitle);
        tvDog = findViewById(R.id.tvDog);
        tvOwner = findViewById(R.id.tvOwner);
        tvTime = findViewById(R.id.tvTime);
        tvArea = findViewById(R.id.tvArea);
        tvEta = findViewById(R.id.tvEta);
        tvNotes = findViewById(R.id.tvNotes);
        tvRequestSent = findViewById(R.id.tvRequestSent);
        btnRequest = findViewById(R.id.btnRequest);
        btnEdit = findViewById(R.id.btnEdit);
        btnRequests = findViewById(R.id.btnRequests);
    }

    private void displayPost() {
        tvTitle.setText(post.getTitle());
        tvDog.setText("שם הכלב: " + post.getDogName());
        String owner = post.getOwnerName() != null && !post.getOwnerName().isEmpty()
                ? post.getOwnerName()
                : "-";
        tvOwner.setText("מפרסם: " + owner);
        tvTime.setText("זמן טיול: " + post.getWalkTime());
        tvArea.setText("אזור כללי: " + post.getArea());
        String eta = post.getEta() != null && !post.getEta().trim().isEmpty()
                ? post.getEta()
                : getString(R.string.label_default_eta);
        tvEta.setText("זמן הגעה משוער: " + eta);

        if (post.getNotes() == null || post.getNotes().trim().isEmpty()) {
            tvNotes.setVisibility(View.GONE);
        } else {
            tvNotes.setText("הערות: " + post.getNotes());
            tvNotes.setVisibility(View.VISIBLE);
        }
    }

    private void setupButtons() {
        String uid = userViewModel.getCurrentUid();
        boolean isOwner = uid != null && uid.equals(post.getOwnerUid());
        boolean ownerMode = User.ROLE_OWNER.equals(UserViewModel.getActiveRole());

        if (isOwner && ownerMode) {
            btnEdit.setVisibility(View.VISIBLE);
            btnRequests.setVisibility(View.VISIBLE);
            btnRequest.setVisibility(View.GONE);
        } else {
            btnEdit.setVisibility(View.GONE);
            btnRequests.setVisibility(View.GONE);
            btnRequest.setVisibility(View.VISIBLE);
        }
    }

    private void setListeners() {
        btnRequest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnRequest.setEnabled(false);
                tvRequestSent.setVisibility(View.VISIBLE);
            }
        });

        btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PostActivity.this, EditPostActivity.class);
                intent.putExtra(EditPostActivity.EXTRA_POST, post);
                startActivity(intent);
                finish();
            }
        });

        btnRequests.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PostActivity.this, RequestsActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                finish();
            }
        });
    }
}
