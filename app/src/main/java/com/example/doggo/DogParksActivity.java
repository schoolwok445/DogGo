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
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doggo.adapters.DogParkAdapter;
import com.example.doggo.models.DogPark;
import com.example.doggo.viewmodels.DogParksViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

import java.util.List;
import java.util.Map;

public class DogParksActivity extends AppCompatActivity {

    private RecyclerView rvDogParks;
    private DogParkAdapter adapter;
    private TextView tvLocationSource;
    private TextView tvError;
    private ProgressBar progressBar;
    private Button btnRefreshLocation;
    private ImageButton btnOpenAi;
    private BottomNavigationView bottomNav;

    private DogParksViewModel viewModel;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    new ActivityResultCallback<Map<String, Boolean>>() {
                        @Override
                        public void onActivityResult(Map<String, Boolean> result) {
                            fetchLocationAndLoadParks();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dog_parks);

        initViews();

        viewModel = new ViewModelProvider(this).get(DogParksViewModel.class);

        initRecyclerView();
        observeState();
        setListeners();
        setupBottomNav();

        requestLocationOrLoad();
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.setSelectedItemId(R.id.nav_parks);
    }

    private void initViews() {
        rvDogParks = findViewById(R.id.rvDogParks);
        tvLocationSource = findViewById(R.id.tvLocationSource);
        tvError = findViewById(R.id.tvError);
        progressBar = findViewById(R.id.progressBar);
        btnRefreshLocation = findViewById(R.id.btnRefreshLocation);
        btnOpenAi = findViewById(R.id.btnOpenAi);
        bottomNav = findViewById(R.id.bottomNav);
    }

    private void initRecyclerView() {
        adapter = new DogParkAdapter(new DogParkAdapter.OnDogParkClickListener() {
            @Override
            public void onDogParkClick(DogPark park) {
                openInMaps(park);
            }
        });
        rvDogParks.setLayoutManager(new LinearLayoutManager(this));
        rvDogParks.setAdapter(adapter);
    }

    private void observeState() {
        viewModel.getDogParks().observe(this, new Observer<List<DogPark>>() {
            @Override
            public void onChanged(List<DogPark> parks) {
                adapter.setParks(parks);
            }
        });

        viewModel.getIsUpdating().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean updating) {
                boolean busy = Boolean.TRUE.equals(updating);
                progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
                btnRefreshLocation.setEnabled(!busy);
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

        viewModel.getUsingDeviceLocation().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean usingGps) {
                if (Boolean.TRUE.equals(usingGps)) {
                    tvLocationSource.setText(R.string.parks_location_gps);
                } else {
                    tvLocationSource.setText(R.string.parks_location_default);
                }
            }
        });
    }

    private void setListeners() {
        btnRefreshLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requestLocationOrLoad();
            }
        });

        btnOpenAi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DogParksActivity.this, AiAssistantActivity.class);
                startActivity(intent);
            }
        });
    }

    private void requestLocationOrLoad() {
        boolean hasFine = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean hasCoarse = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        if (hasFine || hasCoarse) {
            fetchLocationAndLoadParks();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void fetchLocationAndLoadParks() {
        Location bestLocation = getLastKnownLocationSafely();
        if (bestLocation != null) {
            viewModel.loadDogParks(bestLocation.getLatitude(), bestLocation.getLongitude(), true);
        } else {
            viewModel.loadDogParksAtDefaultLocation();
        }
    }

    private Location getLastKnownLocationSafely() {
        boolean hasFine = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean hasCoarse = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        if (!hasFine && !hasCoarse) {
            return null;
        }
        LocationManager manager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (manager == null) {
            return null;
        }
        Location best = null;
        List<String> providers = manager.getProviders(true);
        for (String provider : providers) {
            try {
                Location candidate = manager.getLastKnownLocation(provider);
                if (candidate == null) {
                    continue;
                }
                if (best == null || candidate.getAccuracy() < best.getAccuracy()) {
                    best = candidate;
                }
            } catch (SecurityException ignored) {
            }
        }
        return best;
    }

    private void openInMaps(DogPark park) {
        if (park.getLatitude() == 0.0 && park.getLongitude() == 0.0) {
            return;
        }
        String uriString = "geo:" + park.getLatitude() + "," + park.getLongitude()
                + "?q=" + park.getLatitude() + "," + park.getLongitude()
                + "(" + Uri.encode(park.getName()) + ")";
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriString));
        try {
            startActivity(mapIntent);
        } catch (ActivityNotFoundException ignored) {
        }
    }

    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_parks) {
                    return true;
                }
                Class<?> target = null;
                if (id == R.id.nav_feed) {
                    target = HomeActivity.class;
                } else if (id == R.id.nav_requests) {
                    target = RequestsActivity.class;
                } else if (id == R.id.nav_profile) {
                    target = ProfileActivity.class;
                }
                if (target != null) {
                    Intent intent = new Intent(DogParksActivity.this, target);
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(intent);
                    return true;
                }
                return false;
            }
        });
    }
}
