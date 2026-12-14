package com.example.doggo.models;

public class DogPark {

    private final String name;
    private final String neighborhood;
    private final String address;
    private final String distanceLabel;
    private final String walkingTimeLabel;
    private final String features;
    private final double latitude;
    private final double longitude;
    private final double distanceMeters;

    public DogPark(String name, String neighborhood, String distanceLabel, String features) {
        this(name, neighborhood, "", distanceLabel, "", features, 0.0, 0.0, 0.0);
    }

    public DogPark(
            String name,
            String neighborhood,
            String address,
            String distanceLabel,
            String walkingTimeLabel,
            String features,
            double latitude,
            double longitude,
            double distanceMeters) {
        this.name = name;
        this.neighborhood = neighborhood;
        this.address = address;
        this.distanceLabel = distanceLabel;
        this.walkingTimeLabel = walkingTimeLabel;
        this.features = features;
        this.latitude = latitude;
        this.longitude = longitude;
        this.distanceMeters = distanceMeters;
    }

    public String getName() {
        return name;
    }

    public String getNeighborhood() {
        return neighborhood;
    }

    public String getAddress() {
        return address;
    }

    public String getDistanceLabel() {
        return distanceLabel;
    }

    public String getWalkingTimeLabel() {
        return walkingTimeLabel;
    }

    public String getFeatures() {
        return features;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getDistanceMeters() {
        return distanceMeters;
    }
}
