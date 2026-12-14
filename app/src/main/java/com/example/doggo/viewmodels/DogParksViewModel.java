package com.example.doggo.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.doggo.callbacks.DataCallback;
import com.example.doggo.models.DogPark;
import com.example.doggo.repositories.DogParkRepository;

import java.util.ArrayList;
import java.util.List;

public class DogParksViewModel extends ViewModel {

    private final MutableLiveData<List<DogPark>> dogParks =
            new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isUpdating =
            new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage =
            new MutableLiveData<>("");
    private final MutableLiveData<Boolean> usingDeviceLocation =
            new MutableLiveData<>(false);

    private final DogParkRepository repository;
    private boolean cleared = false;

    public DogParksViewModel() {
        repository = new DogParkRepository();
    }

    public LiveData<List<DogPark>> getDogParks() {
        return dogParks;
    }

    public LiveData<Boolean> getIsUpdating() {
        return isUpdating;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getUsingDeviceLocation() {
        return usingDeviceLocation;
    }

    public void loadDogParks(double lat, double lng, boolean fromDeviceLocation) {
        if (cleared || Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }
        usingDeviceLocation.setValue(fromDeviceLocation);
        errorMessage.setValue("");
        isUpdating.setValue(true);

        repository.getKfarSabaDogParks(lat, lng, createCallback());
    }

    public void loadDogParksAtDefaultLocation() {
        if (cleared || Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }
        usingDeviceLocation.setValue(false);
        errorMessage.setValue("");
        isUpdating.setValue(true);

        repository.getKfarSabaDogParksFromCenter(createCallback());
    }

    private DataCallback<List<DogPark>> createCallback() {
        return new DataCallback<List<DogPark>>() {
            @Override
            public void onSuccess(List<DogPark> result) {
                if (cleared) {
                    return;
                }
                dogParks.setValue(result);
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
