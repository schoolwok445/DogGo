package com.example.doggo.models;

public class UserProfile {

    public static final String ROLE_OWNER = "OWNER";
    public static final String ROLE_WALKER = "WALKER";
    public static final String ROLE_BOTH = "BOTH";

    private String uid;
    private String fullName;
    private String phone;
    private String dateOfBirth;
    private String generalArea;
    private String role;

    public UserProfile() {
    }

    public UserProfile(
            String uid,
            String fullName,
            String phone,
            String dateOfBirth,
            String generalArea,
            String role) {
        this.uid = uid;
        this.fullName = fullName;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
        this.generalArea = generalArea;
        this.role = role;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGeneralArea() {
        return generalArea;
    }

    public void setGeneralArea(String generalArea) {
        this.generalArea = generalArea;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
