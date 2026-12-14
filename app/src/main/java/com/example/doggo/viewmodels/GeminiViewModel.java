package com.example.doggo.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.doggo.callbacks.DataCallback;
import com.example.doggo.repositories.GeminiRepository;

public class GeminiViewModel extends ViewModel {

    private final MutableLiveData<String> answer = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> isUpdating = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>("");

    private final GeminiRepository repository;
    private boolean cleared = false;

    public GeminiViewModel() {
        repository = new GeminiRepository();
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

    public void askQuestion(String prompt) {
        if (cleared || Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }
        if (prompt == null || prompt.trim().isEmpty()) {
            errorMessage.setValue("יש להזין שאלה עבור העוזר");
            return;
        }

        errorMessage.setValue("");
        isUpdating.setValue(true);

        repository.askQuestion(prompt.trim(), new DataCallback<String>() {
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
