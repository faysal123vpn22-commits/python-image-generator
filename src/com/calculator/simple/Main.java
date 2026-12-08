package com.calculator.simple;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class Main extends Activity {

    private TextView display;
    private String currentInput = "";
    private double operand1 = 0;
    private String operator = "";
    private boolean isNewCalculation = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT));
        root.setPadding(16, 16, 16, 16);
        root.setBackgroundColor(0xFF121212);

        display = new TextView(this);
        display.setText("0");
        display.setTextSize(48);
        display.setTextColor(0xFFFFFFFF);
        display.setGravity(View.TEXT_ALIGNMENT_END);
        display.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        display.setBackgroundColor(0xFF333333);
        display.setPadding(24, 24, 24, 24);
        root.addView(display);

        android.widget.GridLayout grid = new android.widget.GridLayout(this);
        grid.setColumnCount(4);
        grid.setLayoutParams(new android.widget.GridLayout.LayoutParams(
                android.widget.GridLayout.LayoutParams.MATCH_PARENT,
                android.widget.GridLayout.LayoutParams.WRAP_CONTENT));
        grid.setPadding(8, 8, 8, 8);
        root.addView(grid);

        String[] buttonLabels = {
                "7", "8", "9", "+",
                "4", "5", "6", "-",
                "1", "2", "3", "×",
                "0", ".", "=", "÷",
                "C", "⌫"
        };

        for (String label : buttonLabels) {
            Button btn = new Button(this);
            btn.setText(label);
            btn.setTextSize(32);
            btn.setBackgroundColor(0xFF333333);
            btn.setTextColor(0xFFFFFFFF);
            btn.setLayoutParams(new android.widget.GridLayout.LayoutParams(
                    0,
                    android.widget.GridLayout.LayoutParams.WRAP_CONTENT));
            btn.setOnClickListener(v -> handleButtonClick(label));
            grid.addView(btn);
        }

        setContentView(root);
    }

    private void handleButtonClick(String text) {
        switch (text) {
            case "C":
                resetState();
                updateDisplay();
                break;
            case "⌫":
                if (!currentInput.isEmpty()) {
                    currentInput = currentInput.substring(0, currentInput.length() - 1);
                    updateDisplay();
                }
                break;
            case "=":
                calculate();
                break;
            case "+":
            case "-":
            case "×":
            case "÷":
                if (!currentInput.isEmpty()) {
                    try {
                        operand1 = Double.parseDouble(currentInput);
                        operator = text;
                        isNewCalculation = true;
                    } catch (NumberFormatException e) {
                        showError();
                    }
                }
                break;
            default:
                if (isNewCalculation) {
                    currentInput = text;
                    isNewCalculation = false;
                } else if (currentInput.length() < 15) {
                    currentInput += text;
                }
                updateDisplay();
                break;
        }
    }

    private void calculate() {
        if (operator.isEmpty() || currentInput.isEmpty()) return;

        try {
            double operand2 = Double.parseDouble(currentInput);
            double result = 0;

            switch (operator) {
                case "+":
                    result = operand1 + operand2;
                    break;
                case "-":
                    result = operand1 - operand2;
                    break;
                case "×":
                    result = operand1 * operand2;
                    break;
                case "÷":
                    if (operand2 == 0) {
                        display.setText("Error");
                        resetState();
                        return;
                    }
                    result = operand1 / operand2;
                    break;
            }

            currentInput = formatResult(result);
            display.setText(currentInput);

            operand1 = result;
            operator = "";
            isNewCalculation = true;

        } catch (NumberFormatException e) {
            showError();
        }
    }

    private String formatResult(double value) {
        String s = String.format(Locale.US, "%.10f", value);
        int i = s.length() - 1;
        while (i > 0 && s.charAt(i) == '0') i--;
        if (i >= 0 && s.charAt(i) == '.') i--;
        return s.substring(0, i + 1);
    }

    private void resetState() {
        currentInput = "";
        operand1 = 0;
        operator = "";
        isNewCalculation = true;
    }

    private void updateDisplay() {
        if (currentInput.isEmpty()) {
            display.setText("0");
        } else {
            display.setText(currentInput);
        }
    }

    private void showError() {
        display.setText("Error");
        Toast.makeText(Main.this, "خطأ في الحساب", Toast.LENGTH_SHORT).show();
        resetState();
    }
}