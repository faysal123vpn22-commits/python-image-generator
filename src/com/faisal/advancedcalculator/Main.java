package com.faisal.advancedcalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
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
    private StringBuilder currentExpression = new StringBuilder();
    private boolean isResultDisplayed = false;
    private boolean isDegreeMode = true;
    private final List<String> history = new ArrayList<>();
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.##########");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);
        tvHistory = findViewById(R.id.tvHistory);

        setupNumberButtons();
        setupOperatorButtons();
        setupFunctionButtons();
        setupControlButtons();
    }

    private void setupNumberButtons() {
        int[] numberIds = {
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
            R.id.btnDot
        };
        for (int id : numberIds) {
            Button btn = findViewById(id);
            btn.setOnClickListener(v -> onNumberClick(((Button) v).getText().toString()));
        }
    }

    private void setupOperatorButtons() {
        int[] operatorIds = {
            R.id.btnAdd, R.id.btnSub, R.id.btnMul, R.id.btnDiv,
            R.id.btnMod, R.id.btnPow, R.id.btnLParen, R.id.btnRParen
        };
        for (int id : operatorIds) {
            Button btn = findViewById(id);
            btn.setOnClickListener(v -> onOperatorClick(((Button) v).getText().toString()));
        }
    }

    private void setupFunctionButtons() {
        int[] functionIds = {
            R.id.btnSin, R.id.btnCos, R.id.btnTan,
            R.id.btnAsin, R.id.btnAcos, R.id.btnAtan,
            R.id.btnLog, R.id.btnLn, R.id.btnSqrt,
            R.id.btnFactorial, R.id.btnAbs, R.id.btnExp,
            R.id.btnPi, R.id.btnE, R.id.btnDegRad
        };
        for (int id : functionIds) {
            Button btn = findViewById(id);
            btn.setOnClickListener(v -> onFunctionClick(((Button) v).getText().toString()));
        }
    }

    private void setupControlButtons() {
        findViewById(R.id.btnEquals).setOnClickListener(v -> onEqualsClick());
        findViewById(R.id.btnClear).setOnClickListener(v -> onClearClick());
        findViewById(R.id.btnBackspace).setOnClickListener(v -> onBackspaceClick());
        findViewById(R.id.btnHistory).setOnClickListener(v -> toggleHistory());
        findViewById(R.id.btnMemoryAdd).setOnClickListener(v -> memoryAdd());
        findViewById(R.id.btnMemorySub).setOnClickListener(v -> memorySub());
        findViewById(R.id.btnMemoryRecall).setOnClickListener(v -> memoryRecall());
        findViewById(R.id.btnMemoryClear).setOnClickListener(v -> memoryClear());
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
        String lastChar = currentExpression.length() > 0 ? currentExpression.substring(currentExpression.length() - 1) : "";
        if ("+-*/%^".contains(lastChar)) {
            currentExpression.setLength(currentExpression.length() - 1);
        }
        currentExpression.append(op);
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
                currentExpression.append(func).append("(");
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
            String resultStr = DECIMAL_FORMAT.format(result);
            tvResult.setText(resultStr);
            addToHistory(expr + " = " + resultStr);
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
        if (tvHistory.getVisibility() == View.VISIBLE) {
            tvHistory.setVisibility(View.GONE);
        } else {
            StringBuilder hist = new StringBuilder();
            for (int i = history.size() - 1; i >= 0; i--) {
                hist.append(history.get(i)).append("\n");
            }
            tvHistory.setText(hist.length() > 0 ? hist.toString() : "لا يوجد سجل");
            tvHistory.setVisibility(View.VISIBLE);
        }
    }

    private void addToHistory(String entry) {
        history.add(entry);
        if (history.size() > 50) history.remove(0);
    }

    private double memoryValue = 0;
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
               "abs".equals(s) || "exp".equals(s) || "factorial".equals(s);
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