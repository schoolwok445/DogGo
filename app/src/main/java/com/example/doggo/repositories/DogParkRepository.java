package com.example.doggo.repositories;

import com.example.doggo.callbacks.DataCallback;
import com.example.doggo.dao.DogParkDAO;
import com.example.doggo.models.DogPark;

import java.util.List;

public class DogParkRepository {

    private final DogParkDAO dao;

    public DogParkRepository() {
        this.dao = new DogParkDAO();
    }

    public void getKfarSabaDogParks(
            double userLat,
            double userLng,
            DataCallback<List<DogPark>> callback) {
        dao.getKfarSabaDogParks(userLat, userLng, callback);
    }

    public void getKfarSabaDogParksFromCenter(DataCallback<List<DogPark>> callback) {
        dao.getKfarSabaDogParks(
                DogParkDAO.KFAR_SABA_CENTER_LAT,
                DogParkDAO.KFAR_SABA_CENTER_LNG,
                callback
        );
    }
}
