package com.example.doggo;

import android.content.Context;

import java.util.List;

public class ParkRepository {

    private final ParkDAO dao;

    public ParkRepository(Context context) {
        dao = new ParkDAO(context);
    }

    public void getParks(double lat, double lng, DataCallback<List<Park>> callback) {
        dao.getParks(lat, lng, callback);
    }

    public void getParksFromCenter(DataCallback<List<Park>> callback) {
        dao.getParks(ParkDAO.DEFAULT_LAT, ParkDAO.DEFAULT_LNG, callback);
    }
}
