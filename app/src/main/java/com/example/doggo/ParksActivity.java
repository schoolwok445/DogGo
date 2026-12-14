package com.example.doggo;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Map;

public class ParksActivity extends AppCompatActivity {

    private RecyclerView rvParks;
    private ParkAdapter adapter;
    private TextView tvLocation;
    private TextView tvError;
    private ProgressBar progressBar;
    private Button btnUpdateLocation;
    private Button btnAi;
    private Button btnNavHome;
    private Button btnNavRequests;
    private Button btnNavProfile;

    private ParkViewModel viewModel;

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    new ActivityResultCallback<Map<String, Boolean>>() {
                        @Override
                        public void onActivityResult(Map<String, Boolean> result) {
                            loadWithBestLocation();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parks);

        initViews();
        viewModel = new ViewModelProvider(this).get(ParkViewModel.class);
        initRecyclerView();
        observeData();
        setListeners();

        if (savedInstanceState == null) {
            requestLocationAndLoad();
        }
    }

    private void initViews() {
        rvParks = findViewById(R.id.rvParks);
        tvLocation = findViewById(R.id.tvLocation);
        tvError = findViewById(R.id.tvError);
        progressBar = findViewById(R.id.progressBar);
        btnUpdateLocation = findViewById(R.id.btnUpdateLocation);
        btnAi = findViewById(R.id.btnAi);
        btnNavHome = findViewById(R.id.btnNavHome);
        btnNavRequests = findViewById(R.id.btnNavRequests);
        btnNavProfile = findViewById(R.id.btnNavProfile);
    }

    private void initRecyclerView() {
        adapter = new ParkAdapter(new ParkAdapter.OnParkClickListener() {
            @Override
            public void onParkClick(Park park) {
                openMap(park);
            }
        });
        rvParks.setLayoutManager(new LinearLayoutManager(this));
        rvParks.setAdapter(adapter);
    }

    private void observeData() {
        viewModel.getParks().observe(this, new Observer<List<Park>>() {
            @Override
            public void onChanged(List<Park> parks) {
                adapter.setParks(parks);
            }
        });

        viewModel.getIsUpdating().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean updating) {
                boolean busy = Boolean.TRUE.equals(updating);
                progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
                btnUpdateLocation.setEnabled(!busy);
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

        viewModel.getUsingGps().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean gps) {
                tvLocation.setText(Boolean.TRUE.equals(gps)
                        ? R.string.label_location_gps
                        : R.string.label_location_default);
            }
        });
    }

    private void setListeners() {
        btnUpdateLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requestLocationAndLoad();
            }
        });

        btnAi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ParksActivity.this, AiActivity.class));
            }
        });

        btnNavHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTab(HomeActivity.class);
            }
        });

        btnNavRequests.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTab(RequestsActivity.class);
            }
        });

        btnNavProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTab(ProfileActivity.class);
            }
        });
    }

    private void requestLocationAndLoad() {
        boolean fine = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean coarse = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        if (fine || coarse) {
            loadWithBestLocation();
        } else {
            permissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void loadWithBestLocation() {
        Location location = getLastKnownLocation();
        if (location != null) {
            viewModel.loadParks(location.getLatitude(), location.getLongitude());
        } else {
            viewModel.loadParksFromCenter();
        }
    }

    private Location getLastKnownLocation() {
        boolean fine = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean coarse = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        if (!fine && !coarse) {
            return null;
        }
        LocationManager manager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (manager == null) {
            return null;
        }
        Location best = null;
        for (String provider : manager.getProviders(true)) {
            try {
                Location candidate = manager.getLastKnownLocation(provider);
                if (candidate != null && (best == null || candidate.getAccuracy() < best.getAccuracy())) {
                    best = candidate;
                }
            } catch (SecurityException ignored) {
            }
        }
        return best;
    }

    private void openMap(Park park) {
        if (park.getLat() == 0.0 && park.getLng() == 0.0) {
            return;
        }
        String uri = "geo:" + park.getLat() + "," + park.getLng()
                + "?q=" + park.getLat() + "," + park.getLng()
                + "(" + Uri.encode(park.getName()) + ")";
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(uri)));
        } catch (ActivityNotFoundException ignored) {
        }
    }

    private void openTab(Class<?> target) {
        Intent intent = new Intent(this, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
    }
}
