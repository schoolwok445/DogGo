package com.example.doggo;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

public class PostViewModel extends ViewModel {

    private final MutableLiveData<List<Post>> posts = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isUpdating = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> saved = new MutableLiveData<>(false);

    private final PostRepository repository;
    private DataSubscription subscription;

    private boolean waitingForSnapshot = false;
    private boolean writing = false;
    private boolean cleared = false;

    public PostViewModel() {
        String uid = new UserRepository().getCurrentUid();
        if (uid == null) {
            repository = null;
            errorMessage.setValue("יש להתחבר תחילה");
            return;
        }
        repository = new PostRepository();
    }

    public LiveData<List<Post>> getPosts() {
        return posts;
    }

    public LiveData<Boolean> getIsUpdating() {
        return isUpdating;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getSaved() {
        return saved;
    }

    private void updateLoadingState() {
        isUpdating.setValue(waitingForSnapshot || writing);
    }

    public void loadPosts() {
        if (repository == null || cleared || Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }

        stopListening();
        errorMessage.setValue("");
        waitingForSnapshot = true;
        updateLoadingState();

        subscription = repository.listenToPosts(new DataCallback<List<Post>>() {
            @Override
            public void onSuccess(List<Post> result) {
                if (cleared) {
                    return;
                }
                posts.setValue(result);
                waitingForSnapshot = false;
                updateLoadingState();
            }

            @Override
            public void onError(Exception e) {
                if (cleared) {
                    return;
                }
                stopListening();
                errorMessage.setValue(e.getMessage());
                waitingForSnapshot = false;
                updateLoadingState();
            }
        });
    }

    public void loadPostsIfNeeded() {
        if (subscription == null && !waitingForSnapshot) {
            loadPosts();
        }
    }

    private void stopListening() {
        if (subscription != null) {
            subscription.remove();
            subscription = null;
        }
    }

    private boolean beginWrite() {
        if (repository == null || cleared) {
            errorMessage.setValue("יש להתחבר תחילה");
            return false;
        }
        if (Boolean.TRUE.equals(isUpdating.getValue())) {
            return false;
        }
        errorMessage.setValue("");
        writing = true;
        updateLoadingState();
        return true;
    }

    public void addPost(Post post) {
        if (!isValidPost(post)) {
            errorMessage.setValue("יש למלא את כל שדות החובה");
            return;
        }
        if (!beginWrite()) {
            return;
        }
        repository.addPost(post, getWriteCallback());
    }

    public void updatePost(Post post) {
        if (post == null || isBlank(post.getId()) || !isValidPost(post)) {
            errorMessage.setValue("יש למלא את כל שדות החובה");
            return;
        }
        if (!beginWrite()) {
            return;
        }
        repository.updatePost(post, getWriteCallback());
    }

    public void deletePost(String postId) {
        if (isBlank(postId)) {
            errorMessage.setValue("לא נבחר פוסט למחיקה");
            return;
        }
        if (!beginWrite()) {
            return;
        }
        repository.deletePost(postId, getWriteCallback());
    }

    private DataCallback<Void> getWriteCallback() {
        return new DataCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (cleared) {
                    return;
                }
                writing = false;
                updateLoadingState();
                saved.setValue(true);
            }

            @Override
            public void onError(Exception e) {
                if (cleared) {
                    return;
                }
                errorMessage.setValue(e.getMessage());
                writing = false;
                updateLoadingState();
            }
        };
    }

    public static boolean isValidPost(Post post) {
        if (post == null) {
            return false;
        }
        return !isBlank(post.getTitle())
                && !isBlank(post.getDogName())
                && !isBlank(post.getWalkTime())
                && !isBlank(post.getArea())
                && !isBlank(post.getAddress());
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    @Override
    protected void onCleared() {
        cleared = true;
        stopListening();
        super.onCleared();
    }
}
