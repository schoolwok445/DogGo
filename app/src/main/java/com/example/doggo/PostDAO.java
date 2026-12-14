package com.example.doggo;

import androidx.annotation.NonNull;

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

public class PostDAO {

    private final CollectionReference posts;

    public PostDAO() {
        posts = FirebaseFirestore.getInstance().collection("walk_posts");
    }

    public void getPosts(DataCallback<List<Post>> callback) {
        posts.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (!task.isSuccessful()) {
                    callback.onError(getError(task));
                    return;
                }
                try {
                    List<Post> list = new ArrayList<>();
                    for (DocumentSnapshot doc : task.getResult()) {
                        Post post = doc.toObject(Post.class);
                        if (post != null) {
                            post.setId(doc.getId());
                            list.add(post);
                        }
                    }
                    callback.onSuccess(list);
                } catch (RuntimeException e) {
                    callback.onError(e);
                }
            }
        });
    }

    public DataSubscription listenToPosts(DataCallback<List<Post>> callback) {
        ListenerRegistration registration = posts.addSnapshotListener(
                new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(QuerySnapshot snapshots, FirebaseFirestoreException error) {
                        if (error != null) {
                            callback.onError(error);
                            return;
                        }
                        if (snapshots == null) {
                            return;
                        }
                        List<Post> list = new ArrayList<>();
                        try {
                            for (DocumentSnapshot doc : snapshots) {
                                Post post = doc.toObject(Post.class);
                                if (post != null) {
                                    post.setId(doc.getId());
                                    list.add(post);
                                }
                            }
                        } catch (RuntimeException e) {
                            callback.onError(e);
                            return;
                        }
                        callback.onSuccess(list);
                    }
                });

        return new DataSubscription() {
            @Override
            public void remove() {
                registration.remove();
            }
        };
    }

    public void addPost(Post post, DataCallback<Void> callback) {
        posts.document()
                .set(toMap(post))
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

    public void updatePost(Post post, DataCallback<Void> callback) {
        posts.document(post.getId())
                .update(toMap(post))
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

    public void deletePost(String postId, DataCallback<Void> callback) {
        posts.document(postId)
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

    private Map<String, Object> toMap(Post post) {
        Map<String, Object> data = new HashMap<>();
        data.put("ownerUid", post.getOwnerUid());
        data.put("ownerName", post.getOwnerName());
        data.put("dogName", post.getDogName());
        data.put("title", post.getTitle());
        data.put("walkTime", post.getWalkTime());
        data.put("area", post.getArea());
        data.put("address", post.getAddress());
        data.put("notes", post.getNotes());
        data.put("eta", post.getEta());
        return data;
    }

    private Exception getError(Task<?> task) {
        Exception error = task.getException();
        return error != null ? error : new Exception("הפעולה בוטלה");
    }
}
