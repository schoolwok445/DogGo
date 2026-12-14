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

import com.example.doggo.viewmodels.GeminiViewModel;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;

public class AiAssistantActivity extends AppCompatActivity {

    private Chip chipHeat;
    private Chip chipParks;
    private Chip chipWalker;
    private EditText etPrompt;
    private Button btnAskGemini;
    private ProgressBar progressBar;
    private TextView tvError;
    private MaterialCardView cardAnswer;
    private TextView tvAnswer;

    private GeminiViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_assistant);

        initViews();

        viewModel = new ViewModelProvider(this).get(GeminiViewModel.class);

        observeState();
        setListeners();
    }

    private void initViews() {
        chipHeat = findViewById(R.id.chipHeat);
        chipParks = findViewById(R.id.chipParks);
        chipWalker = findViewById(R.id.chipWalker);
        etPrompt = findViewById(R.id.etPrompt);
        btnAskGemini = findViewById(R.id.btnAskGemini);
        progressBar = findViewById(R.id.progressBar);
        tvError = findViewById(R.id.tvError);
        cardAnswer = findViewById(R.id.cardAnswer);
        tvAnswer = findViewById(R.id.tvAnswer);
    }

    private void observeState() {
        viewModel.getIsUpdating().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean updating) {
                boolean busy = Boolean.TRUE.equals(updating);
                progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
                btnAskGemini.setEnabled(!busy);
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
                    cardAnswer.setVisibility(View.GONE);
                } else {
                    tvAnswer.setText(answer);
                    cardAnswer.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void setListeners() {
        chipHeat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                askPreset(getString(R.string.ai_chip_heat));
            }
        });

        chipParks.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                askPreset(getString(R.string.ai_chip_parks));
            }
        });

        chipWalker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                askPreset(getString(R.string.ai_chip_walker));
            }
        });

        btnAskGemini.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewModel.askQuestion(etPrompt.getText().toString());
            }
        });
    }

    private void askPreset(String prompt) {
        etPrompt.setText(prompt);
        viewModel.askQuestion(prompt);
    }
}
