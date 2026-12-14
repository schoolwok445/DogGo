package com.example.doggo.repositories;

import com.example.doggo.callbacks.DataCallback;
import com.example.doggo.dao.UserDAO;
import com.example.doggo.models.UserProfile;

public class UserRepository {

    private final UserDAO dao;

    public UserRepository() {
        this.dao = new UserDAO();
    }

    public UserRepository(UserDAO dao) {
        this.dao = dao;
    }

    public String getCurrentUid() {
        return dao.getCurrentUid();
    }

    public String getCurrentEmail() {
        return dao.getCurrentEmail();
    }

    public void signIn(String email, String password, DataCallback<String> callback) {
        dao.signIn(email, password, callback);
    }

    public void signUp(String email, String password, DataCallback<String> callback) {
        dao.signUp(email, password, callback);
    }

    public void signOut() {
        dao.signOut();
    }

    public void getUserProfile(String uid, DataCallback<UserProfile> callback) {
        dao.getUserProfile(uid, callback);
    }

    public void saveUserProfile(UserProfile profile, DataCallback<Void> callback) {
        dao.saveUserProfile(profile, callback);
    }
}
