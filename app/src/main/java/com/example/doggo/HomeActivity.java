package com.example.doggo;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doggo.adapters.WalkPostAdapter;
import com.example.doggo.models.UserProfile;
import com.example.doggo.models.WalkPost;
import com.example.doggo.viewmodels.UserViewModel;
import com.example.doggo.viewmodels.WalkPostsViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.navigation.NavigationBarView;

import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private static final String STATE_ROLE = "state_role";

    private RecyclerView rvWalkPosts;
    private WalkPostAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvError;
    private TextView tvEmptyState;
    private ImageButton btnOpenAi;
    private ImageButton btnReload;
    private MaterialButtonToggleGroup toggleRoleView;
    private ExtendedFloatingActionButton fabCreatePost;
    private BottomNavigationView bottomNav;

    private WalkPostsViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        if (savedInstanceState != null) {
            String savedRole = savedInstanceState.getString(STATE_ROLE);
            if (savedRole != null) {
                UserViewModel.setActiveRole(savedRole);
            }
        }

        initViews();

        viewModel = new ViewModelProvider(this).get(WalkPostsViewModel.class);

        initRecyclerView();
        observeWalkPosts();
        observeUpdating();
        observeErrors();
        setListeners();
        setupBottomNav();
        syncRoleUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.setSelectedItemId(R.id.nav_feed);
        syncRoleUi();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putString(STATE_ROLE, UserViewModel.getActiveRole());
        super.onSaveInstanceState(outState);
    }

    private void initViews() {
        rvWalkPosts = findViewById(R.id.rvWalkPosts);
        progressBar = findViewById(R.id.progressBar);
        tvError = findViewById(R.id.tvError);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        btnOpenAi = findViewById(R.id.btnOpenAi);
        btnReload = findViewById(R.id.btnReload);
        toggleRoleView = findViewById(R.id.toggleRoleView);
        fabCreatePost = findViewById(R.id.fabCreatePost);
        bottomNav = findViewById(R.id.bottomNav);
    }

    private void initRecyclerView() {
        adapter = new WalkPostAdapter(new WalkPostAdapter.OnWalkPostClickListener() {
            @Override
            public void onWalkPostClick(WalkPost post) {
                Intent intent = new Intent(HomeActivity.this, PostDetailsActivity.class);
                intent.putExtra(PostDetailsActivity.EXTRA_WALK_POST, post);
                startActivity(intent);
            }
        });
        rvWalkPosts.setLayoutManager(new LinearLayoutManager(this));
        rvWalkPosts.setAdapter(adapter);
    }

    private void observeWalkPosts() {
        viewModel.getWalkPosts().observe(this, new Observer<List<WalkPost>>() {
            @Override
            public void onChanged(List<WalkPost> walkPosts) {
                adapter.setWalkPosts(walkPosts);
                boolean empty = walkPosts == null || walkPosts.isEmpty();
                boolean busy = Boolean.TRUE.equals(viewModel.getIsUpdating().getValue());
                tvEmptyState.setVisibility(empty && !busy ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void observeUpdating() {
        viewModel.getIsUpdating().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean updating) {
                boolean busy = Boolean.TRUE.equals(updating);
                progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
                btnReload.setEnabled(!busy);
                List<WalkPost> list = viewModel.getWalkPosts().getValue();
                boolean empty = list == null || list.isEmpty();
                tvEmptyState.setVisibility(empty && !busy ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void observeErrors() {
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

    private void syncRoleUi() {
        String activeRole = UserViewModel.getActiveRole();
        if (UserProfile.ROLE_WALKER.equals(activeRole)) {
            if (toggleRoleView.getCheckedButtonId() != R.id.btnViewWalker) {
                toggleRoleView.check(R.id.btnViewWalker);
            }
            fabCreatePost.setVisibility(View.GONE);
        } else {
            if (toggleRoleView.getCheckedButtonId() != R.id.btnViewOwner) {
                toggleRoleView.check(R.id.btnViewOwner);
            }
            fabCreatePost.setVisibility(View.VISIBLE);
        }
    }

    private void setListeners() {
        btnOpenAi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, AiAssistantActivity.class);
                startActivity(intent);
            }
        });

        btnReload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewModel.loadWalkPosts();
            }
        });

        fabCreatePost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, CreatePostActivity.class);
                startActivity(intent);
            }
        });

        toggleRoleView.addOnButtonCheckedListener(new MaterialButtonToggleGroup.OnButtonCheckedListener() {
            @Override
            public void onButtonChecked(MaterialButtonToggleGroup group, int checkedId, boolean isChecked) {
                if (!isChecked) {
                    return;
                }
                if (checkedId == R.id.btnViewWalker) {
                    UserViewModel.setActiveRole(UserProfile.ROLE_WALKER);
                } else if (checkedId == R.id.btnViewOwner) {
                    UserViewModel.setActiveRole(UserProfile.ROLE_OWNER);
                }
                syncRoleUi();
            }
        });
    }

    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_feed) {
                    return true;
                }
                Class<?> target = null;
                if (id == R.id.nav_requests) {
                    target = RequestsActivity.class;
                } else if (id == R.id.nav_parks) {
                    target = DogParksActivity.class;
                } else if (id == R.id.nav_profile) {
                    target = ProfileActivity.class;
                }
                if (target != null) {
                    Intent intent = new Intent(HomeActivity.this, target);
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(intent);
                    return true;
                }
                return false;
            }
        });
    }
}
