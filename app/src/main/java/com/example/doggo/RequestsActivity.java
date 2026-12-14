package com.example.doggo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class RequestsActivity extends AppCompatActivity {

    private static final String STATE_OWNER = "owner_statuses";
    private static final String STATE_WALKER = "walker_statuses";

    private RecyclerView rvRequests;
    private Button btnNavHome;
    private Button btnNavParks;
    private Button btnNavProfile;

    private RequestAdapter adapter;
    private final List<Request> ownerRequests = new ArrayList<>();
    private final List<Request> walkerRequests = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_requests);

        initViews();
        seedRequests();
        restoreStatuses(savedInstanceState);
        initRecyclerView();
        setListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putStringArrayList(STATE_OWNER, collectStatuses(ownerRequests));
        outState.putStringArrayList(STATE_WALKER, collectStatuses(walkerRequests));
        super.onSaveInstanceState(outState);
    }

    private void initViews() {
        rvRequests = findViewById(R.id.rvRequests);
        btnNavHome = findViewById(R.id.btnNavHome);
        btnNavParks = findViewById(R.id.btnNavParks);
        btnNavProfile = findViewById(R.id.btnNavProfile);
    }

    private void seedRequests() {
        ownerRequests.add(new Request(
                "r1",
                "עומר ברק",
                "טיול ערב עם לוקה",
                "כפר סבא - מרכז",
                "ויצמן 110 דירה 4",
                "כ-6 דקות הליכה",
                Request.PENDING
        ));
        ownerRequests.add(new Request(
                "r2",
                "תמר גולן",
                "טיול צהריים עם מקס",
                "שכונה ירוקה 80",
                "אנגל 39 דירה 2",
                "כ-9 דקות הליכה",
                Request.PENDING
        ));

        walkerRequests.add(new Request(
                "w1",
                "דניאל כהן",
                "טיול בוקר עם מילו",
                "ותיקים",
                "אברהם קרן 19 דירה 5",
                "כ-7 דקות הליכה",
                Request.APPROVED
        ));
        walkerRequests.add(new Request(
                "w2",
                "מאיה דוד",
                "טיול אחה״צ עם בל",
                "שכונה 60",
                "דוד זהבי 12 דירה 3",
                "כ-10 דקות הליכה",
                Request.PENDING
        ));
    }

    private ArrayList<String> collectStatuses(List<Request> list) {
        ArrayList<String> result = new ArrayList<>();
        for (Request r : list) {
            result.add(r.getStatus());
        }
        return result;
    }

    private void restoreStatuses(Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            return;
        }
        applyStatuses(ownerRequests, savedInstanceState.getStringArrayList(STATE_OWNER));
        applyStatuses(walkerRequests, savedInstanceState.getStringArrayList(STATE_WALKER));
    }

    private void applyStatuses(List<Request> list, List<String> statuses) {
        if (statuses == null) {
            return;
        }
        int count = Math.min(list.size(), statuses.size());
        for (int i = 0; i < count; i++) {
            list.get(i).setStatus(statuses.get(i));
        }
    }

    private void initRecyclerView() {
        adapter = new RequestAdapter(isOwnerMode(), new RequestAdapter.OnRequestClickListener() {
            @Override
            public void onApprove(Request request) {
                request.setStatus(Request.APPROVED);
                refreshList();
            }

            @Override
            public void onDecline(Request request) {
                request.setStatus(Request.DECLINED);
                refreshList();
            }
        });
        rvRequests.setLayoutManager(new LinearLayoutManager(this));
        rvRequests.setAdapter(adapter);
    }

    private boolean isOwnerMode() {
        return User.ROLE_OWNER.equals(UserViewModel.getActiveRole());
    }

    private void refreshList() {
        boolean ownerMode = isOwnerMode();
        adapter.setRequests(ownerMode ? ownerRequests : walkerRequests, ownerMode);
    }

    private void setListeners() {
        btnNavHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTab(HomeActivity.class);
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
