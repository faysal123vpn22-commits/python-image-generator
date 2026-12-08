package com.faisal.calculator;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class Main extends Activity {
    private TextView display;
    private StringBuilder currentInput = new StringBuilder();
    private Double firstOperand = null;
    private String operator = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);

        display = new TextView(this);
        display.setText("0");
        display.setTextSize(32);
        display.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        root.addView(display);

        String[][] btnLabels = {
            {"7", "8", "9", "/"},
            {"4", "5", "6", "*"},
            {"1", "2", "3", "-"},
            {"0", "C", "=", "+"}
        };

        for (String[] row : btnLabels) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0, 1f
            ));
            for (String label : row) {
                Button btn = new Button(this);
                btn.setText(label);
                btn.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                ));
                final String lbl = label;
                btn.setOnClickListener(v -> onButtonClick(lbl));
                rowLayout.addView(btn);
            }
            root.addView(rowLayout);
        }

        setContentView(root);
    }

    private void onButtonClick(String label) {
        switch (label) {
            case "C":
                currentInput.setLength(0);
                firstOperand = null;
                operator = null;
                display.setText("0");
                break;
            case "=":
                calculate();
                break;
            case "+": case "-": case "*": case "/":
                setOperator(label);
                break;
            default:
                currentInput.append(label);
                display.setText(currentInput.toString());
                break;
        }
    }

    private void setOperator(String op) {
        if (currentInput.length() > 0) {
            firstOperand = Double.parseDouble(currentInput.toString());
            operator = op;
            currentInput.setLength(0);
            display.setText(op);
        }
    }

    private void calculate() {
        if (firstOperand == null || operator == null || currentInput.length() == 0) return;
        double second = Double.parseDouble(currentInput.toString());
        double result = 0;
        switch (operator) {
            case "+": result = firstOperand + second; break;
            case "-": result = firstOperand - second; break;
            case "*": result = firstOperand * second; break;
            case "/": result = (second != 0) ? firstOperand / second : 0; break;
        }
        String resStr = (result == Math.floor(result) && !Double.isInfinite(result))
            ? String.valueOf((long) result) : String.valueOf(result);
        display.setText(resStr);
        currentInput.setLength(0);
        currentInput.append(resStr);
        firstOperand = null;
        operator = null;
    }
}