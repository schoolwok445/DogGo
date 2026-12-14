package com.example.doggo;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class GeminiViewModel extends AndroidViewModel {

    private final MutableLiveData<String> answer = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> isUpdating = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>("");

    private final GeminiRepository repository;
    private boolean cleared = false;

    public GeminiViewModel(@NonNull Application application) {
        super(application);
        repository = new GeminiRepository(application);
    }

    public LiveData<String> getAnswer() {
        return answer;
    }

    public LiveData<Boolean> getIsUpdating() {
        return isUpdating;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void ask(String question) {
        if (cleared || Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }
        if (question == null || question.trim().isEmpty()) {
            errorMessage.setValue("יש להזין שאלה");
            return;
        }
        errorMessage.setValue("");
        isUpdating.setValue(true);

        repository.ask(question.trim(), new DataCallback<String>() {
            @Override
            public void onSuccess(String result) {
                if (cleared) {
                    return;
                }
                answer.setValue(result);
                isUpdating.setValue(false);
            }

            @Override
            public void onError(Exception e) {
                if (cleared) {
                    return;
                }
                errorMessage.setValue(e.getMessage());
                isUpdating.setValue(false);
            }
        });
    }

    @Override
    protected void onCleared() {
        cleared = true;
        super.onCleared();
    }
}
