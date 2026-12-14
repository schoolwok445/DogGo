package com.example.doggo;

import androidx.annotation.NonNull;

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

    public void getUser(String uid, DataCallback<User> callback) {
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
                            DocumentSnapshot doc = task.getResult();
                            if (doc == null || !doc.exists()) {
                                callback.onSuccess(null);
                                return;
                            }
                            User user = doc.toObject(User.class);
                            if (user != null) {
                                user.setUid(doc.getId());
                            }
                            callback.onSuccess(user);
                        } catch (RuntimeException e) {
                            callback.onError(e);
                        }
                    }
                });
    }

    public void saveUser(User user, DataCallback<Void> callback) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", user.getName());
        data.put("phone", user.getPhone());
        data.put("birthDate", user.getBirthDate());
        data.put("area", user.getArea());
        data.put("role", user.getRole());

        users.document(user.getUid())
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
