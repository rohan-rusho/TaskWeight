package com.sang.dancingsmoke;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTaskCount, editTextDifficulty;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textTaskWeightResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTaskCount = findViewById(R.id.editTextTaskCount);
        editTextDifficulty = findViewById(R.id.editTextDifficulty);
        btnCalculate = findViewById(R.id.btnCalculateEffort);
        btnCopy = findViewById(R.id.btnCopyTaskWeight);
        btnShare = findViewById(R.id.btnShareTaskWeight);
        btnReset = findViewById(R.id.btnResetTaskWeight);
        resultCard = findViewById(R.id.resultCardTaskWeight);
        textTaskWeightResult = findViewById(R.id.textTaskWeightResult);

        resultCard.setVisibility(View.VISIBLE);
        textTaskWeightResult.setText("Effort score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateEffort());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateEffort() {
        String tasksStr = editTextTaskCount.getText().toString().trim();
        String difficultyStr = editTextDifficulty.getText().toString().trim();

        if (tasksStr.isEmpty() || difficultyStr.isEmpty()) {
            Toast.makeText(this, "Enter both task count and difficulty.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int tasks = Integer.parseInt(tasksStr);
            float difficulty = Float.parseFloat(difficultyStr);

            if (tasks <= 0 || difficulty < 1 || difficulty > 10) {
                resultText = "Tasks > 0 and difficulty 1-10 required.";
            } else {
                float effort = tasks * difficulty;
                resultText = "Estimated Effort Score: " + String.format("%.2f", effort);
            }

            textTaskWeightResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Estimated Effort Score:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Estimated Effort Score:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Please enter valid numbers.";
            textTaskWeightResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Estimated Effort Score:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("TaskWeight Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Estimated Effort Score:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextTaskCount.setText("");
        editTextDifficulty.setText("");
        resultText = "";
        textTaskWeightResult.setText("Effort score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}