package com.example.doggo;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doggo.adapters.WalkRequestAdapter;
import com.example.doggo.models.UserProfile;
import com.example.doggo.models.WalkRequest;
import com.example.doggo.viewmodels.UserViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

import java.util.ArrayList;
import java.util.List;

public class RequestsActivity extends AppCompatActivity {

    private static final String STATE_OWNER_STATUSES = "state_owner_statuses";
    private static final String STATE_WALKER_STATUSES = "state_walker_statuses";

    private TextView tvRequestsSubtitle;
    private RecyclerView rvRequests;
    private BottomNavigationView bottomNav;

    private WalkRequestAdapter adapter;
    private final List<WalkRequest> ownerRequests = new ArrayList<>();
    private final List<WalkRequest> walkerRequests = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_requests);

        initViews();
        seedSampleRequests();
        restoreStatuses(savedInstanceState);
        initRecyclerView();
        setupBottomNav();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putStringArrayList(STATE_OWNER_STATUSES, collectStatuses(ownerRequests));
        outState.putStringArrayList(STATE_WALKER_STATUSES, collectStatuses(walkerRequests));
        super.onSaveInstanceState(outState);
    }

    private ArrayList<String> collectStatuses(List<WalkRequest> list) {
        ArrayList<String> statuses = new ArrayList<>();
        for (WalkRequest req : list) {
            statuses.add(req.getStatus());
        }
        return statuses;
    }

    private void restoreStatuses(Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            return;
        }
        applyStatuses(ownerRequests, savedInstanceState.getStringArrayList(STATE_OWNER_STATUSES));
        applyStatuses(walkerRequests, savedInstanceState.getStringArrayList(STATE_WALKER_STATUSES));
    }

    private void applyStatuses(List<WalkRequest> list, List<String> statuses) {
        if (statuses == null) {
            return;
        }
        int count = Math.min(list.size(), statuses.size());
        for (int i = 0; i < count; i++) {
            list.get(i).setStatus(statuses.get(i));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.setSelectedItemId(R.id.nav_requests);
        refreshForActiveRole();
    }

    private void initViews() {
        tvRequestsSubtitle = findViewById(R.id.tvRequestsSubtitle);
        rvRequests = findViewById(R.id.rvRequests);
        bottomNav = findViewById(R.id.bottomNav);
    }

    private void seedSampleRequests() {
        ownerRequests.add(new WalkRequest(
                "req1",
                "עומר ברק (דוגווקר)",
                "טיול ערב קצר עם לוקה",
                "הצפון הישן",
                "דיזנגוף 142, דירה 6",
                "כ-6 דקות הליכה",
                WalkRequest.STATUS_PENDING
        ));
        ownerRequests.add(new WalkRequest(
                "req2",
                "תמר גולן (דוגווקרית)",
                "טיול צהריים עם מקס",
                "פלורנטין",
                "ויטל 18, דירה 2",
                "כ-9 דקות הליכה",
                WalkRequest.STATUS_PENDING
        ));

        walkerRequests.add(new WalkRequest(
                "wreq1",
                "בעל הכלב: דניאל כהן",
                "טיול בוקר עם מילו",
                "רמת אביב",
                "ברודצקי 22, דירה 5",
                "כ-7 דקות הליכה",
                WalkRequest.STATUS_APPROVED
        ));
        walkerRequests.add(new WalkRequest(
                "wreq2",
                "בעלת הכלב: מאיה דוד",
                "טיול אחר הצהריים עם בל",
                "לב העיר",
                "שדרות רוטשילד 84, דירה 3",
                "כ-10 דקות הליכה",
                WalkRequest.STATUS_PENDING
        ));
    }

    private void initRecyclerView() {
        boolean ownerMode = isOwnerMode();
        adapter = new WalkRequestAdapter(ownerMode, new WalkRequestAdapter.OnRequestActionListener() {
            @Override
            public void onApprove(WalkRequest request) {
                request.setStatus(WalkRequest.STATUS_APPROVED);
                refreshForActiveRole();
            }

            @Override
            public void onDecline(WalkRequest request) {
                request.setStatus(WalkRequest.STATUS_DECLINED);
                refreshForActiveRole();
            }
        });
        rvRequests.setLayoutManager(new LinearLayoutManager(this));
        rvRequests.setAdapter(adapter);
    }

    private boolean isOwnerMode() {
        return UserProfile.ROLE_OWNER.equals(UserViewModel.getActiveRole());
    }

    private void refreshForActiveRole() {
        boolean ownerMode = isOwnerMode();
        if (ownerMode) {
            tvRequestsSubtitle.setText(R.string.requests_owner_subtitle);
            adapter.setRequests(ownerRequests, true);
        } else {
            tvRequestsSubtitle.setText(R.string.requests_walker_subtitle);
            adapter.setRequests(walkerRequests, false);
        }
    }

    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_requests) {
                    return true;
                }
                Class<?> target = null;
                if (id == R.id.nav_feed) {
                    target = HomeActivity.class;
                } else if (id == R.id.nav_parks) {
                    target = DogParksActivity.class;
                } else if (id == R.id.nav_profile) {
                    target = ProfileActivity.class;
                }
                if (target != null) {
                    Intent intent = new Intent(RequestsActivity.this, target);
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(intent);
                    return true;
                }
                return false;
            }
        });
    }
}
