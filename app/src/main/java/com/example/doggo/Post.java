package com.example.doggo;

import java.io.Serializable;

public class Post implements Serializable {

    private String id;
    private String ownerUid;
    private String ownerName;
    private String dogName;
    private String title;
    private String walkTime;
    private String area;
    private String address;
    private String notes;
    private String eta;

    public Post() {
    }

    public Post(
            String ownerUid,
            String ownerName,
            String dogName,
            String title,
            String walkTime,
            String area,
            String address,
            String notes,
            String eta) {
        this.ownerUid = ownerUid;
        this.ownerName = ownerName;
        this.dogName = dogName;
        this.title = title;
        this.walkTime = walkTime;
        this.area = area;
        this.address = address;
        this.notes = notes;
        this.eta = eta;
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

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getEta() {
        return eta;
    }

    public void setEta(String eta) {
        this.eta = eta;
    }
}
