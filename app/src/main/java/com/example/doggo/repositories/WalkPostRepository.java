package com.example.doggo.repositories;

import com.example.doggo.callbacks.DataCallback;
import com.example.doggo.callbacks.DataSubscription;
import com.example.doggo.dao.WalkPostDAO;
import com.example.doggo.models.WalkPost;

import java.util.List;

public class WalkPostRepository {

    private final WalkPostDAO dao;

    public WalkPostRepository() {
        this.dao = new WalkPostDAO();
    }

    public WalkPostRepository(WalkPostDAO dao) {
        this.dao = dao;
    }

    public void getWalkPosts(DataCallback<List<WalkPost>> callback) {
        dao.getWalkPosts(callback);
    }

    public DataSubscription listenToWalkPosts(DataCallback<List<WalkPost>> callback) {
        return dao.listenToWalkPosts(callback);
    }

    public void addWalkPost(WalkPost post, DataCallback<Void> callback) {
        dao.addWalkPost(post, callback);
    }

    public void updateWalkPost(WalkPost post, DataCallback<Void> callback) {
        dao.updateWalkPost(post, callback);
    }

    public void deleteWalkPost(String postId, DataCallback<Void> callback) {
        dao.deleteWalkPost(postId, callback);
    }
}
