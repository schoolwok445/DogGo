package com.example.doggo.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.doggo.callbacks.DataCallback;
import com.example.doggo.callbacks.DataSubscription;
import com.example.doggo.models.WalkPost;
import com.example.doggo.repositories.UserRepository;
import com.example.doggo.repositories.WalkPostRepository;

import java.util.ArrayList;
import java.util.List;

public class WalkPostsViewModel extends ViewModel {

    private final MutableLiveData<List<WalkPost>> walkPosts =
            new MutableLiveData<>(new ArrayList<>());

    private final MutableLiveData<Boolean> isUpdating =
            new MutableLiveData<>(false);

    private final MutableLiveData<String> errorMessage =
            new MutableLiveData<>("");

    private final WalkPostRepository repository;
    private DataSubscription subscription;

    private boolean waitingForSnapshot = false;
    private boolean writing = false;
    private boolean cleared = false;

    public WalkPostsViewModel() {
        String uid = new UserRepository().getCurrentUid();
        if (uid == null) {
            repository = null;
            errorMessage.setValue("יש להתחבר תחילה");
            return;
        }
        repository = new WalkPostRepository();
        loadWalkPosts();
    }

    public LiveData<List<WalkPost>> getWalkPosts() {
        return walkPosts;
    }

    public LiveData<Boolean> getIsUpdating() {
        return isUpdating;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    private void updateLoadingState() {
        isUpdating.setValue(waitingForSnapshot || writing);
    }

    public void loadWalkPosts() {
        if (repository == null || cleared || Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }

        stopListening();
        errorMessage.setValue("");
        waitingForSnapshot = true;
        updateLoadingState();

        subscription = repository.listenToWalkPosts(new DataCallback<List<WalkPost>>() {
            @Override
            public void onSuccess(List<WalkPost> result) {
                if (cleared) {
                    return;
                }
                walkPosts.setValue(result);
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

    private void stopListening() {
        if (subscription != null) {
            subscription.remove();
            subscription = null;
        }
    }

    private boolean beginOperation() {
        if (repository == null || cleared) {
            return false;
        }
        if (Boolean.TRUE.equals(isUpdating.getValue())) {
            return false;
        }
        if (subscription == null) {
            errorMessage.setValue("יש לרענן את הרשימה לפני ביצוע עדכון");
            return false;
        }
        errorMessage.setValue("");
        writing = true;
        updateLoadingState();
        return true;
    }

    public void deleteWalkPost(String postId) {
        if (postId == null || postId.trim().isEmpty()) {
            errorMessage.setValue("לא נבחר פוסט למחיקה");
            return;
        }
        if (!beginOperation()) {
            return;
        }
        repository.deleteWalkPost(postId, getWriteCallback());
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

    public static boolean isValidPost(WalkPost post) {
        if (post == null) {
            return false;
        }
        return !isBlank(post.getTitle())
                && !isBlank(post.getDogName())
                && !isBlank(post.getWalkTime())
                && !isBlank(post.getGeneralArea())
                && !isBlank(post.getExactAddress());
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
