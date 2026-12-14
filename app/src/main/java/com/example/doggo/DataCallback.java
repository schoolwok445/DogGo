package com.example.doggo;

public interface DataCallback<T> {
    void onSuccess(T result);
    void onError(Exception e);
}
