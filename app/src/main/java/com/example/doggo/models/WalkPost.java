package com.example.doggo.models;

import java.io.Serializable;

public class WalkPost implements Serializable {

    private String id;
    private String ownerUid;
    private String ownerName;
    private String dogName;
    private String title;
    private String walkTime;
    private String generalArea;
    private String exactAddress;
    private String notes;
    private String estimatedEta;

    public WalkPost() {
    }

    public WalkPost(
            String ownerUid,
            String ownerName,
            String dogName,
            String title,
            String walkTime,
            String generalArea,
            String exactAddress,
            String notes,
            String estimatedEta) {
        this.ownerUid = ownerUid;
        this.ownerName = ownerName;
        this.dogName = dogName;
        this.title = title;
        this.walkTime = walkTime;
        this.generalArea = generalArea;
        this.exactAddress = exactAddress;
        this.notes = notes;
        this.estimatedEta = estimatedEta;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOwnerUid() {
        return ownerUid;
    }

    public void setOwnerUid(String ownerUid) {
        this.ownerUid = ownerUid;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getDogName() {
        return dogName;
    }

    public void setDogName(String dogName) {
        this.dogName = dogName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getWalkTime() {
        return walkTime;
    }

    public void setWalkTime(String walkTime) {
        this.walkTime = walkTime;
    }

    public String getGeneralArea() {
        return generalArea;
    }

    public void setGeneralArea(String generalArea) {
        this.generalArea = generalArea;
    }

    public String getExactAddress() {
        return exactAddress;
    }

    public void setExactAddress(String exactAddress) {
        this.exactAddress = exactAddress;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getEstimatedEta() {
        return estimatedEta;
    }

    public void setEstimatedEta(String estimatedEta) {
        this.estimatedEta = estimatedEta;
    }
}
