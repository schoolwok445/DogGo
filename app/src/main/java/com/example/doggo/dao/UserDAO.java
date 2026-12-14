package com.example.doggo.dao;

import androidx.annotation.NonNull;

import com.example.doggo.callbacks.DataCallback;
import com.example.doggo.models.UserProfile;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class UserDAO {

    private final FirebaseAuth auth;
    private final CollectionReference users;

    public UserDAO() {
        auth = FirebaseAuth.getInstance();
        users = FirebaseFirestore.getInstance().collection("users");
    }

    public String getCurrentUid() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    public String getCurrentEmail() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getEmail() : null;
    }

    public void signIn(String email, String password, DataCallback<String> callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (!task.isSuccessful()) {
                            callback.onError(getError(task));
                            return;
                        }
                        FirebaseUser user = auth.getCurrentUser();
                        if (user != null) {
                            callback.onSuccess(user.getUid());
                        } else {
                            callback.onError(new Exception("לא נמצא משתמש מחובר"));
                        }
                    }
                });
    }

    public void signUp(String email, String password, DataCallback<String> callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (!task.isSuccessful()) {
                            callback.onError(getError(task));
                            return;
                        }
                        FirebaseUser user = auth.getCurrentUser();
                        if (user != null) {
                            callback.onSuccess(user.getUid());
                        } else {
                            callback.onError(new Exception("יצירת המשתמש נכשלה"));
                        }
                    }
                });
    }

    public void signOut() {
        auth.signOut();
    }

    public void getUserProfile(String uid, DataCallback<UserProfile> callback) {
        users.document(uid)
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (!task.isSuccessful()) {
                            callback.onError(getError(task));
                            return;
                        }
                        try {
                            DocumentSnapshot snapshot = task.getResult();
                            if (snapshot == null || !snapshot.exists()) {
                                callback.onSuccess(null);
                                return;
                            }
                            UserProfile profile = snapshot.toObject(UserProfile.class);
                            if (profile != null) {
                                profile.setUid(snapshot.getId());
                            }
                            callback.onSuccess(profile);
                        } catch (RuntimeException e) {
                            callback.onError(e);
                        }
                    }
                });
    }

    public void saveUserProfile(UserProfile profile, DataCallback<Void> callback) {
        Map<String, Object> data = new HashMap<>();
        data.put("fullName", profile.getFullName());
        data.put("phone", profile.getPhone());
        data.put("dateOfBirth", profile.getDateOfBirth());
        data.put("generalArea", profile.getGeneralArea());
        data.put("role", profile.getRole());

        users.document(profile.getUid())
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

    private Exception getError(Task<?> task) {
        Exception error = task.getException();
        return error != null ? error : new Exception("הפעולה בוטלה");
    }
}
