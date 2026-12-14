package com.example.doggo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private static final String STATE_ROLE = "role";

    private RecyclerView rvPosts;
    private PostAdapter adapter;
    private Button btnOwnerMode;
    private Button btnWalkerMode;
    private Button btnNewPost;
    private Button btnAi;
    private Button btnReload;
    private Button btnNavRequests;
    private Button btnNavParks;
    private Button btnNavProfile;
    private ProgressBar progressBar;
    private TextView tvError;
    private TextView tvEmpty;

    private PostViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        if (savedInstanceState != null) {
            String role = savedInstanceState.getString(STATE_ROLE);
            if (role != null) {
                UserViewModel.setActiveRole(role);
            }
        }

        initViews();
        viewModel = new ViewModelProvider(this).get(PostViewModel.class);
        initRecyclerView();
        observeData();
        setListeners();
        updateRoleButtons();
        viewModel.loadPostsIfNeeded();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateRoleButtons();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putString(STATE_ROLE, UserViewModel.getActiveRole());
        super.onSaveInstanceState(outState);
    }

    private void initViews() {
        rvPosts = findViewById(R.id.rvPosts);
        btnOwnerMode = findViewById(R.id.btnOwnerMode);
        btnWalkerMode = findViewById(R.id.btnWalkerMode);
        btnNewPost = findViewById(R.id.btnNewPost);
        btnAi = findViewById(R.id.btnAi);
        btnReload = findViewById(R.id.btnReload);
        btnNavRequests = findViewById(R.id.btnNavRequests);
        btnNavParks = findViewById(R.id.btnNavParks);
        btnNavProfile = findViewById(R.id.btnNavProfile);
        progressBar = findViewById(R.id.progressBar);
        tvError = findViewById(R.id.tvError);
        tvEmpty = findViewById(R.id.tvEmpty);
    }

    private void initRecyclerView() {
        adapter = new PostAdapter(new PostAdapter.OnPostClickListener() {
            @Override
            public void onPostClick(Post post) {
                Intent intent = new Intent(HomeActivity.this, PostActivity.class);
                intent.putExtra(PostActivity.EXTRA_POST, post);
                startActivity(intent);
            }
        });
        rvPosts.setLayoutManager(new LinearLayoutManager(this));
        rvPosts.setAdapter(adapter);
    }

    private void observeData() {
        viewModel.getPosts().observe(this, new Observer<List<Post>>() {
            @Override
            public void onChanged(List<Post> posts) {
                adapter.setPosts(posts);
                boolean empty = posts == null || posts.isEmpty();
                boolean busy = Boolean.TRUE.equals(viewModel.getIsUpdating().getValue());
                tvEmpty.setVisibility(empty && !busy ? View.VISIBLE : View.GONE);
            }
        });

        viewModel.getIsUpdating().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean updating) {
                boolean busy = Boolean.TRUE.equals(updating);
                progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
                btnReload.setEnabled(!busy);
                List<Post> list = viewModel.getPosts().getValue();
                boolean empty = list == null || list.isEmpty();
                tvEmpty.setVisibility(empty && !busy ? View.VISIBLE : View.GONE);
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
    }

    private void updateRoleButtons() {
        boolean owner = User.ROLE_OWNER.equals(UserViewModel.getActiveRole());
        btnOwnerMode.setBackgroundTintList(ContextCompat.getColorStateList(
                this, owner ? R.color.primary : R.color.text_secondary));
        btnWalkerMode.setBackgroundTintList(ContextCompat.getColorStateList(
                this, owner ? R.color.text_secondary : R.color.primary));
        btnNewPost.setVisibility(owner ? View.VISIBLE : View.GONE);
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

        btnNewPost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, CreatePostActivity.class));
            }
        });

        btnAi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, AiActivity.class));
            }
        });

        btnReload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewModel.loadPosts();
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

        btnNavProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTab(ProfileActivity.class);
            }
        });
    }

    private void openTab(Class<?> target) {
        Intent intent = new Intent(this, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
    }
}
