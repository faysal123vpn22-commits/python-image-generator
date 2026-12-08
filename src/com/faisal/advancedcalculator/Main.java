package com.faisal.advancedcalculator;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class Main extends Activity {

    private TextView tvExpression;
    private TextView tvResult;
    private TextView tvHistory;
    private ScrollView historyScroll;
    private StringBuilder currentExpression = new StringBuilder();
    private boolean isResultDisplayed = false;
    private boolean isDegreeMode = true;
    private final List<String> history = new ArrayList<>();
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.##########");
    private double memoryValue = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUI();
    }

    private void buildUI() {
        // Main vertical layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(16, 16, 16, 16);
        mainLayout.setBackgroundColor(0xFF1E1E1E);

        // Expression display
        tvExpression = new TextView(this);
        tvExpression.setText("0");
        tvExpression.setTextSize(28);
        tvExpression.setTextColor(0xFFBBBBBB);
        tvExpression.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        tvExpression.setPadding(12, 12, 12, 12);
        tvExpression.setMinHeight(80);
        mainLayout.addView(tvExpression);

        // Result display
        tvResult = new TextView(this);
        tvResult.setText("0");
        tvResult.setTextSize(40);
        tvResult.setTextColor(0xFF00E676);
        tvResult.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        tvResult.setPadding(12, 8, 12, 8);
        tvResult.setMinHeight(70);
        mainLayout.addView(tvResult);

        // History area (initially hidden)
        historyScroll = new ScrollView(this);
        historyScroll.setVisibility(View.GONE);
        historyScroll.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        
        tvHistory = new TextView(this);
        tvHistory.setText("لا يوجد سجل");
        tvHistory.setTextSize(16);
        tvHistory.setTextColor(0xFF888888);
        tvHistory.setPadding(12, 12, 12, 12);
        tvHistory.setGravity(Gravity.START | Gravity.TOP);
        historyScroll.addView(tvHistory);
        mainLayout.addView(historyScroll);

        // Button grid container
        LinearLayout buttonGrid = new LinearLayout(this);
        buttonGrid.setOrientation(LinearLayout.VERTICAL);
        buttonGrid.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 3f));
        mainLayout.addView(buttonGrid);

        // Row 1: Memory & Control
        addButtonRow(buttonGrid, new String[]{"MC", "MR", "M+", "M-", "C", "⌫", "HIST", "DEG/RAD"}, 
            new int[]{0xFF333333, 0xFF333333, 0xFF333333, 0xFF333333, 0xFFD32F2F, 0xFFD32F2F, 0xFF333333, 0xFF333333});

        // Row 2: Functions
        addButtonRow(buttonGrid, new String[]{"sin", "cos", "tan", "asin", "acos", "atan", "log", "ln"},
            new int[]{0xFF424242, 0xFF424242, 0xFF424242, 0xFF424242, 0xFF424242, 0xFF424242, 0xFF424242, 0xFF424242});

        // Row 3: More functions
        addButtonRow(buttonGrid, new String[]{"√", "x²", "xʸ", "x!", "|x|", "exp", "π", "e"},
            new int[]{0xFF424242, 0xFF424242, 0xFF424242, 0xFF424242, 0xFF424242, 0xFF424242, 0xFF424242, 0xFF424242});

        // Row 4: Parentheses & operators
        addButtonRow(buttonGrid, new String[]{"(", ")", "%", "^", "7", "8", "9", "÷"},
            new int[]{0xFF424242, 0xFF424242, 0xFF424242, 0xFF424242, 0xFF2D2D2D, 0xFF2D2D2D, 0xFF2D2D2D, 0xFFFF6D00});

        // Row 5
        addButtonRow(buttonGrid, new String[]{"4", "5", "6", "×", "1", "2", "3", "-"},
            new int[]{0xFF2D2D2D, 0xFF2D2D2D, 0xFF2D2D2D, 0xFFFF6D00, 0xFF2D2D2D, 0xFF2D2D2D, 0xFF2D2D2D, 0xFFFF6D00});

        // Row 6
        addButtonRow(buttonGrid, new String[]{"0", ".", "=", "+"},
            new int[]{0xFF2D2D2D, 0xFF2D2D2D, 0xFF00C853, 0xFFFF6D00}, 
            new float[]{2f, 1f, 2f, 1f});

        setContentView(mainLayout);
    }

    private void addButtonRow(LinearLayout parent, String[] labels, int[] colors) {
        addButtonRow(parent, labels, colors, null);
    }

    private void addButtonRow(LinearLayout parent, String[] labels, int[] colors, float[] weights) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        parent.addView(row);

        for (int i = 0; i < labels.length; i++) {
            Button btn = new Button(this);
            btn.setText(labels[i]);
            btn.setTextSize(18);
            btn.setTextColor(0xFFFFFFFF);
            btn.setBackgroundColor(colors[i]);
            btn.setPadding(8, 16, 8, 16);
            btn.setAllCaps(false);
            
            LinearLayout.LayoutParams params;
            if (weights != null && i < weights.length) {
                params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weights[i]);
            } else {
                params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            }
            params.setMargins(4, 4, 4, 4);
            btn.setLayoutParams(params);
            
            btn.setOnClickListener(v -> onButtonClick(((Button) v).getText().toString()));
            row.addView(btn);
        }
    }

    private void onButtonClick(String label) {
        switch (label) {
            case "0": case "1": case "2": case "3": case "4":
            case "5": case "6": case "7": case "8": case "9":
            case ".":
                onNumberClick(label);
                break;
            case "+": case "-": case "×": case "÷": case "%": case "^":
            case "(": case ")":
                onOperatorClick(label);
                break;
            case "sin": case "cos": case "tan":
            case "asin": case "acos": case "atan":
            case "log": case "ln": case "√":
            case "|x|": case "exp": case "x²": case "xʸ": case "x!":
            case "π": case "e":
            case "DEG/RAD":
                onFunctionClick(label);
                break;
            case "=":
                onEqualsClick();
                break;
            case "C":
                onClearClick();
                break;
            case "⌫":
                onBackspaceClick();
                break;
            case "HIST":
                toggleHistory();
                break;
            case "MC":
                memoryClear();
                break;
            case "MR":
                memoryRecall();
                break;
            case "M+":
                memoryAdd();
                break;
            case "M-":
                memorySub();
                break;
        }
    }

    private void onNumberClick(String input) {
        if (isResultDisplayed) {
            currentExpression.setLength(0);
            isResultDisplayed = false;
        }
        currentExpression.append(input);
        updateExpressionDisplay();
    }

    private void onOperatorClick(String op) {
        if (isResultDisplayed) {
            isResultDisplayed = false;
        }
        String internalOp = op;
        if ("×".equals(op)) internalOp = "*";
        else if ("÷".equals(op)) internalOp = "/";
        
        String lastChar = currentExpression.length() > 0 ? currentExpression.substring(currentExpression.length() - 1) : "";
        if ("+-*/%^".contains(lastChar)) {
            currentExpression.setLength(currentExpression.length() - 1);
        }
        currentExpression.append(internalOp);
        updateExpressionDisplay();
    }

    private void onFunctionClick(String func) {
        if (isResultDisplayed) {
            currentExpression.setLength(0);
            isResultDisplayed = false;
        }
        switch (func) {
            case "sin": case "cos": case "tan":
            case "asin": case "acos": case "atan":
            case "log": case "ln": case "√":
            case "|x|": case "exp": case "x!":
                String internalFunc = func;
                if ("√".equals(func)) internalFunc = "sqrt";
                else if ("x²".equals(func)) internalFunc = "pow2";
                else if ("xʸ".equals(func)) internalFunc = "^";
                else if ("x!".equals(func)) internalFunc = "factorial";
                else if ("|x|".equals(func)) internalFunc = "abs";
                currentExpression.append(internalFunc).append("(");
                break;
            case "π":
                currentExpression.append("π");
                break;
            case "e":
                currentExpression.append("e");
                break;
            case "DEG/RAD":
                isDegreeMode = !isDegreeMode;
                Toast.makeText(this, isDegreeMode ? "نظام الدرجات (DEG)" : "نظام الراديان (RAD)", Toast.LENGTH_SHORT).show();
                break;
        }
        updateExpressionDisplay();
    }

    private void onEqualsClick() {
        String expr = currentExpression.toString().trim();
        if (expr.isEmpty()) return;

        try {
            double result = evaluateExpression(expr);
            if (Double.isNaN(result)) {
                tvResult.setText("خطأ");
            } else if (Double.isInfinite(result)) {
                tvResult.setText("∞");
            } else {
                String resultStr = DECIMAL_FORMAT.format(result);
                tvResult.setText(resultStr);
                addToHistory(expr + " = " + resultStr);
            }
            isResultDisplayed = true;
        } catch (Exception e) {
            tvResult.setText("خطأ");
            Toast.makeText(this, "تعبير غير صالح: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void onClearClick() {
        currentExpression.setLength(0);
        tvResult.setText("0");
        updateExpressionDisplay();
    }

    private void onBackspaceClick() {
        if (currentExpression.length() > 0) {
            currentExpression.deleteCharAt(currentExpression.length() - 1);
            updateExpressionDisplay();
        }
    }

    private void toggleHistory() {
        if (historyScroll.getVisibility() == View.VISIBLE) {
            historyScroll.setVisibility(View.GONE);
        } else {
            StringBuilder hist = new StringBuilder();
            for (int i = history.size() - 1; i >= 0; i--) {
                hist.append(history.get(i)).append("\n");
            }
            tvHistory.setText(hist.length() > 0 ? hist.toString() : "لا يوجد سجل");
            historyScroll.setVisibility(View.VISIBLE);
        }
    }

    private void addToHistory(String entry) {
        history.add(entry);
        if (history.size() > 50) history.remove(0);
    }

    private void memoryAdd() {
        try {
            memoryValue += Double.parseDouble(tvResult.getText().toString());
            Toast.makeText(this, "M+ : " + DECIMAL_FORMAT.format(memoryValue), Toast.LENGTH_SHORT).show();
        } catch (Exception ignored) {}
    }
    private void memorySub() {
        try {
            memoryValue -= Double.parseDouble(tvResult.getText().toString());
            Toast.makeText(this, "M- : " + DECIMAL_FORMAT.format(memoryValue), Toast.LENGTH_SHORT).show();
        } catch (Exception ignored) {}
    }
    private void memoryRecall() {
        currentExpression.append(DECIMAL_FORMAT.format(memoryValue));
        updateExpressionDisplay();
    }
    private void memoryClear() {
        memoryValue = 0;
        Toast.makeText(this, "الذاكرة مسحت", Toast.LENGTH_SHORT).show();
    }

    private void updateExpressionDisplay() {
        String expr = currentExpression.toString()
            .replace("*", "×")
            .replace("/", "÷")
            .replace("^", "^")
            .replace("sqrt", "√")
            .replace("pow2", "²")
            .replace("factorial", "!")
            .replace("abs", "|x|");
        tvExpression.setText(expr.isEmpty() ? "0" : expr);
    }

    // ===== Expression Evaluator (Shunting Yard + RPN) =====
    private double evaluateExpression(String expr) {
        List<String> tokens = tokenize(expr);
        List<String> rpn = toRPN(tokens);
        return evaluateRPN(rpn);
    }

    private List<String> tokenize(String expr) {
        List<String> tokens = new ArrayList<>();
        StringBuilder num = new StringBuilder();
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (Character.isDigit(c) || c == '.') {
                num.append(c);
            } else {
                if (num.length() > 0) {
                    tokens.add(num.toString());
                    num.setLength(0);
                }
                if (c == ' ') continue;
                if (isOperator(c) || c == '(' || c == ')' || c == ',') {
                    tokens.add(String.valueOf(c));
                } else if (Character.isLetter(c)) {
                    StringBuilder func = new StringBuilder();
                    while (i < expr.length() && Character.isLetter(expr.charAt(i))) {
                        func.append(expr.charAt(i++));
                    }
                    i--;
                    tokens.add(func.toString());
                } else if (c == 'π') {
                    tokens.add("π");
                } else if (c == 'e') {
                    tokens.add("e");
                }
            }
        }
        if (num.length() > 0) tokens.add(num.toString());
        return tokens;
    }

    private boolean isOperator(char c) {
        return "+-*/%^".indexOf(c) >= 0;
    }

    private int precedence(String op) {
        switch (op) {
            case "+": case "-": return 1;
            case "*": case "/": case "%": return 2;
            case "^": return 3;
            default: return 0;
        }
    }

    private boolean isRightAssociative(String op) {
        return "^".equals(op);
    }

    private List<String> toRPN(List<String> tokens) {
        List<String> output = new ArrayList<>();
        Stack<String> stack = new Stack<>();

        for (String token : tokens) {
            if (isNumber(token) || "π".equals(token) || "e".equals(token)) {
                output.add(token);
            } else if (isFunction(token)) {
                stack.push(token);
            } else if (",".equals(token)) {
                while (!stack.isEmpty() && !"(".equals(stack.peek())) {
                    output.add(stack.pop());
                }
            } else if (isOperator(token.charAt(0))) {
                while (!stack.isEmpty() && isOperator(stack.peek().charAt(0)) &&
                       (precedence(stack.peek()) > precedence(token) ||
                        (precedence(stack.peek()) == precedence(token) && !isRightAssociative(token)))) {
                    output.add(stack.pop());
                }
                stack.push(token);
            } else if ("(".equals(token)) {
                stack.push(token);
            } else if (")".equals(token)) {
                while (!stack.isEmpty() && !"(".equals(stack.peek())) {
                    output.add(stack.pop());
                }
                if (!stack.isEmpty() && "(".equals(stack.peek())) stack.pop();
                if (!stack.isEmpty() && isFunction(stack.peek())) {
                    output.add(stack.pop());
                }
            }
        }
        while (!stack.isEmpty()) output.add(stack.pop());
        return output;
    }

    private boolean isNumber(String s) {
        try { Double.parseDouble(s); return true; } catch (Exception e) { return false; }
    }

    private boolean isFunction(String s) {
        return "sin".equals(s) || "cos".equals(s) || "tan".equals(s) ||
               "asin".equals(s) || "acos".equals(s) || "atan".equals(s) ||
               "log".equals(s) || "ln".equals(s) || "sqrt".equals(s) ||
               "abs".equals(s) || "exp".equals(s) || "factorial".equals(s) || "pow2".equals(s);
    }

    private double evaluateRPN(List<String> rpn) {
        Stack<Double> stack = new Stack<>();
        for (String token : rpn) {
            if (isNumber(token)) {
                stack.push(Double.parseDouble(token));
            } else if ("π".equals(token)) {
                stack.push(Math.PI);
            } else if ("e".equals(token)) {
                stack.push(Math.E);
            } else if (isOperator(token.charAt(0))) {
                double b = stack.pop();
                double a = stack.pop();
                stack.push(applyOperator(token, a, b));
            } else if (isFunction(token)) {
                double a = stack.pop();
                stack.push(applyFunction(token, a));
            }
        }
        return stack.pop();
    }

    private double applyOperator(String op, double a, double b) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/": return b != 0 ? a / b : Double.NaN;
            case "%": return a % b;
            case "^": return Math.pow(a, b);
            default: return Double.NaN;
        }
    }

    private double applyFunction(String func, double a) {
        double rad = isDegreeMode ? Math.toRadians(a) : a;
        switch (func) {
            case "sin": return Math.sin(rad);
            case "cos": return Math.cos(rad);
            case "tan": return Math.tan(rad);
            case "asin": return isDegreeMode ? Math.toDegrees(Math.asin(a)) : Math.asin(a);
            case "acos": return isDegreeMode ? Math.toDegrees(Math.acos(a)) : Math.acos(a);
            case "atan": return isDegreeMode ? Math.toDegrees(Math.atan(a)) : Math.atan(a);
            case "log": return Math.log10(a);
            case "ln": return Math.log(a);
            case "sqrt": return Math.sqrt(a);
            case "abs": return Math.abs(a);
            case "exp": return Math.exp(a);
            case "factorial": return factorial((long) a);
            case "pow2": return a * a;
            default: return Double.NaN;
        }
    }

    private double factorial(long n) {
        if (n < 0) return Double.NaN;
        if (n > 20) return Double.POSITIVE_INFINITY;
        double result = 1;
        for (long i = 2; i <= n; i++) result *= i;
        return result;
    }
}