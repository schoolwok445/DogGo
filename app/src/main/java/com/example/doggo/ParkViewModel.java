package com.example.doggo;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;

public class ParkViewModel extends AndroidViewModel {

    private final MutableLiveData<List<Park>> parks = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isUpdating = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> usingGps = new MutableLiveData<>(false);

    private final ParkRepository repository;
    private boolean cleared = false;

    public ParkViewModel(@NonNull Application application) {
        super(application);
        repository = new ParkRepository(application);
    }

    public LiveData<List<Park>> getParks() {
        return parks;
    }

    public LiveData<Boolean> getIsUpdating() {
        return isUpdating;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getUsingGps() {
        return usingGps;
    }

    public void loadParks(double lat, double lng) {
        if (cleared || Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }
        usingGps.setValue(true);
        errorMessage.setValue("");
        isUpdating.setValue(true);
        repository.getParks(lat, lng, createCallback());
    }

    public void loadParksFromCenter() {
        if (cleared || Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }
        usingGps.setValue(false);
        errorMessage.setValue("");
        isUpdating.setValue(true);
        repository.getParksFromCenter(createCallback());
    }

    private DataCallback<List<Park>> createCallback() {
        return new DataCallback<List<Park>>() {
            @Override
            public void onSuccess(List<Park> result) {
                if (cleared) {
                    return;
                }
                parks.setValue(result);
                isUpdating.setValue(false);
            }

            @Override
            public void onError(Exception e) {
                if (cleared) {
                    return;
                }
                errorMessage.setValue(e.getMessage());
                isUpdating.setValue(false);
            }
        };
    }

    @Override
    protected void onCleared() {
        cleared = true;
        super.onCleared();
    }
}
