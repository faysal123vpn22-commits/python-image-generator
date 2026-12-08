package com.calculator.simple;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class Main extends Activity {

    private TextView display;
    private String currentInput = "";
    private double operand1 = 0;
    private String operator = "";
    private boolean isNewCalculation = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Create UI programmatically to avoid using R
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT));
        root.setPadding(16, 16, 16, 16);
        root.setBackgroundColor(0xFF121212); // dark background

        // Display TextView
        display = new TextView(this);
        display.setText("0");
        display.setTextSize(48);
        display.setTextColor(0xFFFFFFFF);
        display.setGravity(Gravity.END);
        display.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        display.setBackgroundColor(0xFF333333);
        root.addView(display);

        // GridLayout for buttons (4 columns)
        android.widget.GridLayout grid = new android.widget.GridLayout(this);
        grid.setColumnCount(4);
        grid.setLayoutParams(new android.widget.GridLayout.LayoutParams(
                android.widget.GridLayout.LayoutParams.MATCH_PARENT,
                android.widget.GridLayout.LayoutParams.WRAP_CONTENT));
        grid.setPadding(8, 8, 8, 8);
        root.addView(grid);

        // Button texts in order (row-major)
        String[] buttonLabels = {
                "7", "8", "9", "+",
                "4", "5", "6", "-",
                "1", "2", "3", "×",
                "0", ".", "=", "÷",
                "C", "⌫"
        };

        for (int i = 0; i < buttonLabels.length; i++) {
            String label = buttonLabels[i];
            Button btn = new Button(this);
            btn.setText(label);
            btn.setTextSize(32);
            btn.setBackgroundColor(0xFF333333);
            btn.setTextColor(0xFFFFFFFF);
            android.widget.GridLayout.LayoutParams params = new android.widget.GridLayout.LayoutParams();
            params.width = 0;
            params.height = android.widget.GridLayout.LayoutParams.WRAP_CONTENT;
            params.columnSpec = android.widget.GridLayout.spec(android.widget.GridLayout.UNDEFINED, 1f);
            btn.setLayoutParams(params);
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
                    operand1 = Double.parseDouble(currentInput);
                    operator = text;
                    isNewCalculation = true;
                }
                break;
            default: // digits or decimal point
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

            // Format result to remove trailing zeros
            String formatted = String.format(java.util.Locale.US, "%.10f", result);
            formatted = StringUtil.replaceTrailingZeros(formatted);
            currentInput = formatted;
            display.setText(currentInput);

            operand1 = result;
            operator = "";
            isNewCalculation = true;

        } catch (NumberFormatException e) {
            display.setText("Error");
            resetState();
        }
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

    // Helper to remove trailing zeros and dot
    private static class StringUtil {
        static String replaceTrailingZeros(String s) {
            int i = s.length() - 1;
            while (i > 0 && s.charAt(i) == '0') i--;
            if (i >= 0 && s.charAt(i) == '.') i--;
            return s.substring(0, i + 1);
        }
    }
}