package com.example.doggo;

public class Request {

    public static final String PENDING = "PENDING";
    public static final String APPROVED = "APPROVED";
    public static final String DECLINED = "DECLINED";

    private final String id;
    private final String personName;
    private final String postTitle;
    private final String area;
    private final String address;
    private final String eta;
    private String status;

    public Request(
            String id,
            String personName,
            String postTitle,
            String area,
            String address,
            String eta,
            String status) {
        this.id = id;
        this.personName = personName;
        this.postTitle = postTitle;
        this.area = area;
        this.address = address;
        this.eta = eta;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getPersonName() {
        return personName;
    }

    public String getPostTitle() {
        return postTitle;
    }

    public String getArea() {
        return area;
    }

    public String getAddress() {
        return address;
    }

    public String getEta() {
        return eta;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
