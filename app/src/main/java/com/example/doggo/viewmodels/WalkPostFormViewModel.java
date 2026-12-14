package com.example.doggo.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.doggo.callbacks.DataCallback;
import com.example.doggo.models.WalkPost;
import com.example.doggo.repositories.UserRepository;
import com.example.doggo.repositories.WalkPostRepository;

public class WalkPostFormViewModel extends ViewModel {

    private final MutableLiveData<Boolean> isUpdating = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> operationSuccess = new MutableLiveData<>(false);

    private final WalkPostRepository repository;
    private final UserRepository userRepository;
    private boolean cleared = false;

    public WalkPostFormViewModel() {
        userRepository = new UserRepository();
        if (userRepository.getCurrentUid() == null) {
            repository = null;
            errorMessage.setValue("יש להתחבר תחילה");
            return;
        }
        repository = new WalkPostRepository();
    }

    public LiveData<Boolean> getIsUpdating() {
        return isUpdating;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getOperationSuccess() {
        return operationSuccess;
    }

    public void addWalkPost(WalkPost post) {
        if (repository == null || cleared) {
            errorMessage.setValue("יש להתחבר תחילה");
            return;
        }
        if (Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }
        if (!WalkPostsViewModel.isValidPost(post)) {
            errorMessage.setValue("יש למלא את כל שדות החובה של הפוסט");
            return;
        }

        errorMessage.setValue("");
        isUpdating.setValue(true);

        repository.addWalkPost(post, getWriteCallback());
    }

    public void updateWalkPost(WalkPost post) {
        if (repository == null || cleared) {
            errorMessage.setValue("יש להתחבר תחילה");
            return;
        }
        if (Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }
        if (post == null || post.getId() == null || post.getId().trim().isEmpty()
                || !WalkPostsViewModel.isValidPost(post)) {
            errorMessage.setValue("יש למלא את כל שדות החובה של הפוסט");
            return;
        }

        errorMessage.setValue("");
        isUpdating.setValue(true);

        repository.updateWalkPost(post, getWriteCallback());
    }

    public void deleteWalkPost(String postId) {
        if (repository == null || cleared) {
            errorMessage.setValue("יש להתחבר תחילה");
            return;
        }
        if (Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }
        if (postId == null || postId.trim().isEmpty()) {
            errorMessage.setValue("מזהה הפוסט חסר");
            return;
        }

        errorMessage.setValue("");
        isUpdating.setValue(true);

        repository.deleteWalkPost(postId, getWriteCallback());
    }

    private DataCallback<Void> getWriteCallback() {
        return new DataCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (cleared) {
                    return;
                }
                isUpdating.setValue(false);
                operationSuccess.setValue(true);
            }

            @Override
            public void onError(Exception e) {
                if (cleared) {
                    return;
                }
                errorMessage.setValue(e.getMessage());
                isUpdating.setValue(false);
            }
        };
    }

    @Override
    protected void onCleared() {
        cleared = true;
        super.onCleared();
    }
}
