package com.example.doggo;

import java.util.List;

public class PostRepository {

    private final PostDAO dao;

    public PostRepository() {
        dao = new PostDAO();
    }

    public void getPosts(DataCallback<List<Post>> callback) {
        dao.getPosts(callback);
    }

    public DataSubscription listenToPosts(DataCallback<List<Post>> callback) {
        return dao.listenToPosts(callback);
    }

    public void addPost(Post post, DataCallback<Void> callback) {
        dao.addPost(post, callback);
    }

    public void updatePost(Post post, DataCallback<Void> callback) {
        dao.updatePost(post, callback);
    }

    public void deletePost(String postId, DataCallback<Void> callback) {
        dao.deletePost(postId, callback);
    }
}
