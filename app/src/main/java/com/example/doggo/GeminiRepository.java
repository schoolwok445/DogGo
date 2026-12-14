package com.example.doggo;

import android.content.Context;

public class GeminiRepository {

    private final GeminiDAO dao;

    public GeminiRepository(Context context) {
        dao = new GeminiDAO(context);
    }

    public void ask(String question, DataCallback<String> callback) {
        dao.ask(question, callback);
    }
}
