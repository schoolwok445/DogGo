package com.example.doggo;

public class UserRepository {

    private final UserDAO dao;

    public UserRepository() {
        dao = new UserDAO();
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

    public void getUser(String uid, DataCallback<User> callback) {
        dao.getUser(uid, callback);
    }

    public void saveUser(User user, DataCallback<Void> callback) {
        dao.saveUser(user, callback);
    }
}
