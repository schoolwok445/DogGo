package com.example.doggo.callbacks;

public interface DataCallback<T> {

    void onSuccess(T result);

    void onError(Exception e);
}
