package com.example.doggo.repositories;

import com.example.doggo.callbacks.DataCallback;
import com.example.doggo.dao.GeminiDAO;

public class GeminiRepository {

    private final GeminiDAO dao;

    public GeminiRepository() {
        this.dao = new GeminiDAO();
    }

    public void askQuestion(String prompt, DataCallback<String> callback) {
        dao.generateResponse(prompt, callback);
    }
}
