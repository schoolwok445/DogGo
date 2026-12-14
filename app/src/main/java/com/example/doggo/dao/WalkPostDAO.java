package com.example.doggo.dao;

import androidx.annotation.NonNull;

import com.example.doggo.callbacks.DataCallback;
import com.example.doggo.callbacks.DataSubscription;
import com.example.doggo.models.WalkPost;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WalkPostDAO {

    private final CollectionReference walkPosts;

    public WalkPostDAO() {
        walkPosts = FirebaseFirestore.getInstance().collection("walk_posts");
    }

    public void getWalkPosts(DataCallback<List<WalkPost>> callback) {
        walkPosts.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (!task.isSuccessful()) {
                    callback.onError(getError(task));
                    return;
                }
                try {
                    List<WalkPost> postList = new ArrayList<>();
                    for (DocumentSnapshot document : task.getResult()) {
                        WalkPost post = document.toObject(WalkPost.class);
                        if (post != null) {
                            post.setId(document.getId());
                            postList.add(post);
                        }
                    }
                    callback.onSuccess(postList);
                } catch (RuntimeException e) {
                    callback.onError(e);
                }
            }
        });
    }

    public DataSubscription listenToWalkPosts(DataCallback<List<WalkPost>> callback) {
        ListenerRegistration registration = walkPosts.addSnapshotListener(
                new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(
                            QuerySnapshot snapshots,
                            FirebaseFirestoreException error) {
                        if (error != null) {
                            callback.onError(error);
                            return;
                        }
                        if (snapshots == null) {
                            return;
                        }
                        List<WalkPost> postList = new ArrayList<>();
                        try {
                            for (DocumentSnapshot document : snapshots) {
                                WalkPost post = document.toObject(WalkPost.class);
                                if (post != null) {
                                    post.setId(document.getId());
                                    postList.add(post);
                                }
                            }
                        } catch (RuntimeException e) {
                            callback.onError(e);
                            return;
                        }
                        callback.onSuccess(postList);
                    }
                });

        return new DataSubscription() {
            @Override
            public void remove() {
                registration.remove();
            }
        };
    }

    public void addWalkPost(WalkPost post, DataCallback<Void> callback) {
        Map<String, Object> data = toPostMap(post);
        walkPosts.document()
                .set(data)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            callback.onSuccess(null);
                        } else {
                            callback.onError(getError(task));
                        }
                    }
                });
    }

    public void updateWalkPost(WalkPost post, DataCallback<Void> callback) {
        Map<String, Object> data = toPostMap(post);
        walkPosts.document(post.getId())
                .update(data)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            callback.onSuccess(null);
                        } else {
                            callback.onError(getError(task));
                        }
                    }
                });
    }

    public void deleteWalkPost(String postId, DataCallback<Void> callback) {
        walkPosts.document(postId)
                .delete()
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            callback.onSuccess(null);
                        } else {
                            callback.onError(getError(task));
                        }
                    }
                });
    }

    private Map<String, Object> toPostMap(WalkPost post) {
        Map<String, Object> data = new HashMap<>();
        data.put("ownerUid", post.getOwnerUid());
        data.put("ownerName", post.getOwnerName());
        data.put("dogName", post.getDogName());
        data.put("title", post.getTitle());
        data.put("walkTime", post.getWalkTime());
        data.put("generalArea", post.getGeneralArea());
        data.put("exactAddress", post.getExactAddress());
        data.put("notes", post.getNotes());
        data.put("estimatedEta", post.getEstimatedEta());
        return data;
    }

    private Exception getError(Task<?> task) {
        Exception error = task.getException();
        return error != null ? error : new Exception("הפעולה בוטלה");
    }
}
