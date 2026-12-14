package com.example.doggo;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.doggo.models.UserProfile;
import com.example.doggo.models.WalkPost;
import com.example.doggo.viewmodels.UserViewModel;

public class PostDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_WALK_POST = "walk_post";

    private TextView tvTitle;
    private TextView tvDogName;
    private TextView tvOwnerName;
    private TextView tvWalkTime;
    private TextView tvGeneralArea;
    private TextView tvEstimatedEta;
    private TextView tvNotes;
    private TextView tvRequestConfirmation;
    private Button btnRequestWalk;
    private Button btnEditPost;
    private Button btnManageRequests;

    private UserViewModel userViewModel;
    private WalkPost walkPost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_details);

        walkPost = readPostExtra();
        if (walkPost == null) {
            finish();
            return;
        }

        initViews();
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        displayPost(walkPost);
        configureActions();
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
        tvTitle = findViewById(R.id.tvTitle);
        tvDogName = findViewById(R.id.tvDogName);
        tvOwnerName = findViewById(R.id.tvOwnerName);
        tvWalkTime = findViewById(R.id.tvWalkTime);
        tvGeneralArea = findViewById(R.id.tvGeneralArea);
        tvEstimatedEta = findViewById(R.id.tvEstimatedEta);
        tvNotes = findViewById(R.id.tvNotes);
        tvRequestConfirmation = findViewById(R.id.tvRequestConfirmation);
        btnRequestWalk = findViewById(R.id.btnRequestWalk);
        btnEditPost = findViewById(R.id.btnEditPost);
        btnManageRequests = findViewById(R.id.btnManageRequests);
    }

    private void displayPost(WalkPost post) {
        tvTitle.setText(post.getTitle());
        tvDogName.setText(getString(R.string.label_dog_name) + ": " + post.getDogName());

        String ownerText = post.getOwnerName() != null && !post.getOwnerName().isEmpty()
                ? post.getOwnerName()
                : "-";
        tvOwnerName.setText(getString(R.string.label_owner_name) + ": " + ownerText);
        tvWalkTime.setText(getString(R.string.label_walk_time) + ": " + post.getWalkTime());
        tvGeneralArea.setText(getString(R.string.label_general_area) + ": " + post.getGeneralArea());

        String eta = post.getEstimatedEta();
        if (eta == null || eta.trim().isEmpty()) {
            eta = getString(R.string.default_eta_placeholder);
        }
        tvEstimatedEta.setText(getString(R.string.label_estimated_eta) + ": " + eta);

        String notes = post.getNotes();
        if (notes == null || notes.trim().isEmpty()) {
            tvNotes.setVisibility(View.GONE);
        } else {
            tvNotes.setText(getString(R.string.label_notes) + ": " + notes);
            tvNotes.setVisibility(View.VISIBLE);
        }
    }

    private void configureActions() {
        String currentUid = userViewModel.getCurrentUid();
        boolean isOwner = currentUid != null && currentUid.equals(walkPost.getOwnerUid());
        boolean inOwnerMode = UserProfile.ROLE_OWNER.equals(UserViewModel.getActiveRole());

        if (isOwner && inOwnerMode) {
            btnEditPost.setVisibility(View.VISIBLE);
            btnManageRequests.setVisibility(View.VISIBLE);
            btnRequestWalk.setVisibility(View.GONE);
        } else {
            btnEditPost.setVisibility(View.GONE);
            btnManageRequests.setVisibility(View.GONE);
            btnRequestWalk.setVisibility(View.VISIBLE);
        }
    }

    private void setListeners() {
        btnRequestWalk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnRequestWalk.setEnabled(false);
                tvRequestConfirmation.setVisibility(View.VISIBLE);
            }
        });

        btnEditPost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PostDetailsActivity.this, EditPostActivity.class);
                intent.putExtra(EditPostActivity.EXTRA_WALK_POST, walkPost);
                startActivity(intent);
                finish();
            }
        });

        btnManageRequests.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PostDetailsActivity.this, RequestsActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                finish();
            }
        });
    }
}
