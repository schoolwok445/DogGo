package com.example.doggo;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

public class AiActivity extends AppCompatActivity {

    private EditText etQuestion;
    private Button btnAsk;
    private ProgressBar progressBar;
    private TextView tvError;
    private TextView tvAnswer;

    private GeminiViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai);

        initViews();
        viewModel = new ViewModelProvider(this).get(GeminiViewModel.class);
        observeData();
        setListeners();
    }

    private void initViews() {
        etQuestion = findViewById(R.id.etQuestion);
        btnAsk = findViewById(R.id.btnAsk);
        progressBar = findViewById(R.id.progressBar);
        tvError = findViewById(R.id.tvError);
        tvAnswer = findViewById(R.id.tvAnswer);
    }

    private void observeData() {
        viewModel.getIsUpdating().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean updating) {
                boolean busy = Boolean.TRUE.equals(updating);
                progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
                btnAsk.setEnabled(!busy);
            }
        });

        viewModel.getErrorMessage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String message) {
                if (message == null || message.isEmpty()) {
                    tvError.setVisibility(View.GONE);
                } else {
                    tvError.setText(message);
                    tvError.setVisibility(View.VISIBLE);
                }
            }
        });

        viewModel.getAnswer().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String answer) {
                if (answer == null || answer.isEmpty()) {
                    tvAnswer.setVisibility(View.GONE);
                } else {
                    tvAnswer.setText(answer);
                    tvAnswer.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void setListeners() {
        btnAsk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewModel.ask(etQuestion.getText().toString());
            }
        });
    }
}
