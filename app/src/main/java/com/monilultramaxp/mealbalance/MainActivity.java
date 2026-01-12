package com.monilultramaxp.mealbalance;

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

    private EditText editTextCaloriesEaten, editTextTargetCalories;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textMealBalanceResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextCaloriesEaten = findViewById(R.id.editTextCaloriesEaten);
        editTextTargetCalories = findViewById(R.id.editTextTargetCalories);
        btnCalculate = findViewById(R.id.btnCalculateMealBalance);
        btnCopy = findViewById(R.id.btnCopyMealBalance);
        btnShare = findViewById(R.id.btnShareMealBalance);
        btnReset = findViewById(R.id.btnResetMealBalance);
        resultCard = findViewById(R.id.resultCardMealBalance);
        textMealBalanceResult = findViewById(R.id.textMealBalanceResult);

        resultCard.setVisibility(View.VISIBLE);
        textMealBalanceResult.setText("Remaining calorie balance will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateMealBalance());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateMealBalance() {
        String eatenStr = editTextCaloriesEaten.getText().toString().trim();
        String targetStr = editTextTargetCalories.getText().toString().trim();

        if (eatenStr.isEmpty() || targetStr.isEmpty()) {
            Toast.makeText(this, "Enter calories eaten and target.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int eaten = Integer.parseInt(eatenStr);
            int target = Integer.parseInt(targetStr);

            if (eaten < 0 || target < 0) {
                resultText = "Calories must be ≥ 0.";
            } else {
                int balance = target - eaten;
                if (balance < 0) balance = 0;
                resultText = "Remaining Calorie Balance: " + balance;
            }

            textMealBalanceResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Remaining Calorie Balance:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Remaining Calorie Balance:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Please enter valid numbers.";
            textMealBalanceResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Remaining Calorie Balance:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("MealBalance Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Remaining Calorie Balance:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextCaloriesEaten.setText("");
        editTextTargetCalories.setText("");
        resultText = "";
        textMealBalanceResult.setText("Remaining calorie balance will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}