package com.example.doggo;

public class Park {

    private final String name;
    private final String address;
    private final String area;
    private final String distanceText;
    private final String walkTimeText;
    private final String notes;
    private final double lat;
    private final double lng;
    private final double distanceMeters;

    public Park(
            String name,
            String address,
            String area,
            String distanceText,
            String walkTimeText,
            String notes,
            double lat,
            double lng,
            double distanceMeters) {
        this.name = name;
        this.address = address;
        this.area = area;
        this.distanceText = distanceText;
        this.walkTimeText = walkTimeText;
        this.notes = notes;
        this.lat = lat;
        this.lng = lng;
        this.distanceMeters = distanceMeters;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getArea() {
        return area;
    }

    public String getDistanceText() {
        return distanceText;
    }

    public String getWalkTimeText() {
        return walkTimeText;
    }

    public String getNotes() {
        return notes;
    }

    public double getLat() {
        return lat;
    }

    public double getLng() {
        return lng;
    }

    public double getDistanceMeters() {
        return distanceMeters;
    }
}
