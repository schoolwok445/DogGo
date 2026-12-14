package com.example.doggo;

public class User {

    public static final String ROLE_OWNER = "OWNER";
    public static final String ROLE_WALKER = "WALKER";
    public static final String ROLE_BOTH = "BOTH";

    private String uid;
    private String name;
    private String phone;
    private String birthDate;
    private String area;
    private String role;

    public User() {
    }

    public User(String uid, String name, String phone, String birthDate, String area, String role) {
        this.uid = uid;
        this.name = name;
        this.phone = phone;
        this.birthDate = birthDate;
        this.area = area;
        this.role = role;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
