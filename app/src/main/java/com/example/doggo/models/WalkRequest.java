package com.example.doggo.models;

public class WalkRequest {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_DECLINED = "DECLINED";

    private String id;
    private String walkerName;
    private String postTitle;
    private String generalArea;
    private String exactAddress;
    private String estimatedEta;
    private String status;

    public WalkRequest(
            String id,
            String walkerName,
            String postTitle,
            String generalArea,
            String exactAddress,
            String estimatedEta,
            String status) {
        this.id = id;
        this.walkerName = walkerName;
        this.postTitle = postTitle;
        this.generalArea = generalArea;
        this.exactAddress = exactAddress;
        this.estimatedEta = estimatedEta;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getWalkerName() {
        return walkerName;
    }

    public String getPostTitle() {
        return postTitle;
    }

    public String getGeneralArea() {
        return generalArea;
    }

    public String getExactAddress() {
        return exactAddress;
    }

    public String getEstimatedEta() {
        return estimatedEta;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
