package com.faisal.calculator;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.content.ContextCompat;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

public class Main extends Activity {

    private TextView tvHistory;
    private TextView tvCurrent;
    private StringBuilder currentInput = new StringBuilder();
    private StringBuilder historyExpression = new StringBuilder();

    // Button labels in 5 rows x 4 cols
    private static final String[][] BUTTONS = {
            {"C", "(", ")", "%"},
            {"sin", "cos", "tan", "√"},
            {"7", "8", "9", "÷"},
            {"4", "5", "6", "×"},
            {"1", "2", "3", "-"},
            {"0", ".", "=", "+"}
    };

    // Colors (Material 3 Dark)
    private static final int BG_COLOR = 0xFF121212;
    private static final int SURFACE_COLOR = 0xFF1E1E1E;
    private static final int PRIMARY_CONTAINER = 0xFF6750A4;
    private static final int ON_PRIMARY_CONTAINER = 0xFFFFFFFF;
    private static final int ON_SURFACE = 0xFFE6E1E5;
    private static final int ON_SURFACE_VARIANT = 0xFFCAC4D0;
    private static final int OUTLINE = 0xFF79747E;
    private static final int ERROR_COLOR = 0xFFCF6679;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUI();
    }

    private void buildUI() {
        // Root ConstraintLayout
        ConstraintLayout root = new ConstraintLayout(this);
        root.setId(View.generateViewId());
        root.setBackgroundColor(BG_COLOR);
        ConstraintLayout.LayoutParams rootParams = new ConstraintLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        root.setLayoutParams(rootParams);

        // History TextView (top)
        tvHistory = new TextView(this);
        tvHistory.setId(View.generateViewId());
        tvHistory.setTextSize(18);
        tvHistory.setTextColor(ON_SURFACE_VARIANT);
        tvHistory.setGravity(Gravity.END | Gravity.BOTTOM);
        tvHistory.setPadding(24, 16, 24, 8);
        tvHistory.setMaxLines(2);
        tvHistory.setEllipsize(android.text.TextUtils.TruncateAt.END);

        // Current TextView (below history)
        tvCurrent = new TextView(this);
        tvCurrent.setId(View.generateViewId());
        tvCurrent.setTextSize(48);
        tvCurrent.setTextColor(ON_SURFACE);
        tvCurrent.setGravity(Gravity.END | Gravity.BOTTOM);
        tvCurrent.setPadding(24, 8, 24, 16);
        tvCurrent.setTypeface(android.graphics.Typeface.MONOSPACE);
        tvCurrent.setText("0");

        // GridLayout for buttons
        GridLayout grid = new GridLayout(this);
        grid.setId(View.generateViewId());
        grid.setColumnCount(4);
        grid.setRowCount(BUTTONS.length);
        grid.setAlignmentMode(GridLayout.ALIGN_BOUNDS);
        grid.setUseDefaultMargins(true);

        // Add views to root
        root.addView(tvHistory);
        root.addView(tvCurrent);
        root.addView(grid);

        // Constraints
        ConstraintSet set = new ConstraintSet();
        set.clone(root);

        // History: top, start, end
        set.connect(tvHistory.getId(), ConstraintSet.TOP, root.getId(), ConstraintSet.TOP, 0);
        set.connect(tvHistory.getId(), ConstraintSet.START, root.getId(), ConstraintSet.START, 0);
        set.connect(tvHistory.getId(), ConstraintSet.END, root.getId(), ConstraintSet.END, 0);

        // Current: below history, start, end
        set.connect(tvCurrent.getId(), ConstraintSet.TOP, tvHistory.getId(), ConstraintSet.BOTTOM, 0);
        set.connect(tvCurrent.getId(), ConstraintSet.START, root.getId(), ConstraintSet.START, 0);
        set.connect(tvCurrent.getId(), ConstraintSet.END, root.getId(), ConstraintSet.END, 0);

        // Grid: below current, start, end, bottom
        set.connect(grid.getId(), ConstraintSet.TOP, tvCurrent.getId(), ConstraintSet.BOTTOM, 16);
        set.connect(grid.getId(), ConstraintSet.START, root.getId(), ConstraintSet.START, 16);
        set.connect(grid.getId(), ConstraintSet.END, root.getId(), ConstraintSet.END, 16);
        set.connect(grid.getId(), ConstraintSet.BOTTOM, root.getId(), ConstraintSet.BOTTOM, 16);

        // Vertical chain for history/current/grid to distribute space if needed
        set.createVerticalChain(root.getId(), ConstraintSet.TOP,
                new int[]{tvHistory.getId(), tvCurrent.getId(), grid.getId()},
                null, new float[]{0, 0, 1}, ConstraintSet.CHAIN_SPREAD);

        set.applyTo(root);

        // Create buttons
        for (int r = 0; r < BUTTONS.length; r++) {
            for (int c = 0; c < 4; c++) {
                String label = BUTTONS[r][c];
                Button btn = createButton(label, r, c);
                GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                lp.rowSpec = GridLayout.spec(r, 1f, GridLayout.FILL);
                lp.columnSpec = GridLayout.spec(c, 1f, GridLayout.FILL);
                lp.setGravity(Gravity.FILL);
                lp.setMargins(8, 8, 8, 8);
                btn.setLayoutParams(lp);
                grid.addView(btn);
            }
        }

        setContentView(root);
    }

    private Button createButton(String label, int row, int col) {
        Button btn = new Button(this, null, 0, com.google.android.material.R.style.Widget_Material3_Button_Elevated);
        btn.setText(label);
        btn.setTextSize(20);
        btn.setAllCaps(false);
        btn.setTypeface(android.graphics.Typeface.MONOSPACE);
        btn.setMinHeight(0);
        btn.setMinWidth(0);
        btn.setPadding(0, 0, 0, 0);
        btn.setInscription(null);

        // Style based on button type
        boolean isOperator = label.matches("[÷×\\-+=%]") || label.equals("=");
        boolean isFunction = label.matches("sin|cos|tan|√");
        boolean isClear = label.equals("C");

        if (isClear) {
            btn.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent));
            btn.setTextColor(ERROR_COLOR);
            btn.setBackgroundResource(com.google.android.material.R.drawable.mtrl_btn_outlined_bg);
            // Custom outline color via tint
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(OUTLINE));
        } else if (isOperator || isFunction) {
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(PRIMARY_CONTAINER));
            btn.setTextColor(ON_PRIMARY_CONTAINER);
        } else {
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(SURFACE_COLOR));
            btn.setTextColor(ON_SURFACE);
        }

        btn.setOnClickListener(v -> onButtonClick(label));
        btn.setOnLongClickListener(v -> {
            // Haptic feedback on long press
            v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            return true;
        });
        return btn;
    }

    private void onButtonClick(String label) {
        performHapticFeedback();
        switch (label) {
            case "C":
                clearAll();
                break;
            case "=":
                evaluate();
                break;
            case "√":
                appendFunction("sqrt");
                break;
            case "sin":
                appendFunction("sin");
                break;
            case "cos":
                appendFunction("cos");
                break;
            case "tan":
                appendFunction("tan");
                break;
            case "%":
                appendOperator("%");
                break;
            case "÷":
                appendOperator("/");
                break;
            case "×":
                appendOperator("*");
                break;
            case "-":
                appendOperator("-");
                break;
            case "+":
                appendOperator("+");
                break;
            default: // digits and dot
                appendNumber(label);
        }
        updateDisplay();
    }

    private void performHapticFeedback() {
        tvCurrent.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);
    }

    private void appendNumber(String num) {
        if (currentInput.length() == 0 && num.equals("0")) return; // prevent leading zero
        if (num.equals(".") && currentInput.toString().contains(".")) return; // one dot per number
        currentInput.append(num);
    }

    private void appendOperator(String op) {
        if (currentInput.length() == 0) {
            // Allow negative sign at start
            if (op.equals("-") && historyExpression.length() == 0) {
                currentInput.append(op);
                return;
            }
            // If last char in history is operator, replace it
            if (historyExpression.length() > 0 && isOperator(historyExpression.charAt(historyExpression.length() - 1))) {
                historyExpression.setCharAt(historyExpression.length() - 1, op.charAt(0));
            }
            return;
        }
        // Move current to history with operator
        historyExpression.append(currentInput).append(op);
        currentInput.setLength(0);
    }

    private void appendFunction(String func) {
        // Functions like sin(, cos(, sqrt(
        if (currentInput.length() > 0) {
            // If there's a number, treat as multiplication? e.g., 2sin( -> 2*sin(
            historyExpression.append(currentInput).append("*");
            currentInput.setLength(0);
        }
        historyExpression.append(func).append("(");
    }

    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/' || c == '%';
    }

    private void clearAll() {
        currentInput.setLength(0);
        historyExpression.setLength(0);
        tvCurrent.setText("0");
        tvHistory.setText("");
    }

    private void evaluate() {
        if (currentInput.length() == 0 && historyExpression.length() == 0) return;

        String fullExpr = historyExpression.toString() + currentInput.toString();
        // Balance parentheses
        int open = countOccurrences(fullExpr, '(');
        int close = countOccurrences(fullExpr, ')');
        for (int i = 0; i < open - close; i++) fullExpr += ")";

        tvHistory.setText(formatForDisplay(fullExpr));

        try {
            double result = evaluateExpression(fullExpr);
            String resultStr = formatResult(result);
            tvCurrent.setText(resultStr);
            // Prepare for next calculation: result becomes current input, history cleared
            currentInput.setLength(0);
            currentInput.append(resultStr);
            historyExpression.setLength(0);
        } catch (Exception e) {
            tvCurrent.setText("خطأ");
            tvCurrent.setTextColor(ERROR_COLOR);
            currentInput.setLength(0);
            historyExpression.setLength(0);
        }
    }

    private int countOccurrences(String s, char c) {
        int count = 0;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == c) count++;
        return count;
    }

    private String formatForDisplay(String expr) {
        return expr.replace("*", "×").replace("/", "÷").replace("sqrt", "√");
    }

    private String formatResult(double val) {
        if (Double.isNaN(val) || Double.isInfinite(val)) return "خطأ";
        if (val == (long) val) return String.format("%d", (long) val);
        return String.format("%.10f", val).replaceAll("0*$", "").replaceAll("\\.$", "");
    }

    private void updateDisplay() {
        String display = historyExpression.toString() + currentInput.toString();
        if (display.isEmpty()) display = "0";
        tvCurrent.setText(formatForDisplay(display));
        tvCurrent.setTextColor(ON_SURFACE);
    }

    // ---------- Expression Evaluator (Shunting-yard + RPN) ----------
    private double evaluateExpression(String expr) throws Exception {
        // Tokenize
        java.util.List<String> tokens = tokenize(expr);
        // Convert to RPN
        java.util.List<String> rpn = toRPN(tokens);
        // Evaluate RPN
        return evalRPN(rpn);
    }

    private java.util.List<String> tokenize(String expr) {
        java.util.List<String> tokens = new java.util.ArrayList<>();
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
                // Functions: sin, cos, tan, sqrt
                if (Character.isLetter(c)) {
                    StringBuilder func = new StringBuilder();
                    while (i < expr.length() && Character.isLetter(expr.charAt(i))) {
                        func.append(expr.charAt(i++));
                    }
                    i--; // step back
                    tokens.add(func.toString());
                } else {
                    tokens.add(String.valueOf(c));
                }
            }
        }
        if (num.length() > 0) tokens.add(num.toString());
        return tokens;
    }

    private static final Map<String, Integer> PRECEDENCE = new HashMap<>();
    static {
        PRECEDENCE.put("+", 1);
        PRECEDENCE.put("-", 1);
        PRECEDENCE.put("*", 2);
        PRECEDENCE.put("/", 2);
        PRECEDENCE.put("%", 2);
        PRECEDENCE.put("^", 3);
    }

    private java.util.List<String> toRPN(java.util.List<String> tokens) {
        java.util.List<String> output = new java.util.ArrayList<>();
        Deque<String> stack = new ArrayDeque<>();

        for (String token : tokens) {
            if (isNumber(token)) {
                output.add(token);
            } else if (isFunction(token)) {
                stack.push(token);
            } else if (token.equals("(")) {
                stack.push(token);
            } else if (token.equals(")")) {
                while (!stack.isEmpty() && !stack.peek().equals("(")) {
                    output.add(stack.pop());
                }
                if (!stack.isEmpty() && stack.peek().equals("(")) stack.pop(); // pop '('
                if (!stack.isEmpty() && isFunction(stack.peek())) {
                    output.add(stack.pop()); // pop function
                }
            } else if (isOperator(token)) {
                while (!stack.isEmpty() && isOperator(stack.peek()) &&
                        PRECEDENCE.get(stack.peek()) >= PRECEDENCE.get(token)) {
                    output.add(stack.pop());
                }
                stack.push(token);
            }
        }
        while (!stack.isEmpty()) output.add(stack.pop());
        return output;
    }

    private boolean isNumber(String s) {
        try { Double.parseDouble(s); return true; } catch (Exception e) { return false; }
    }

    private boolean isFunction(String s) {
        return s.equals("sin") || s.equals("cos") || s.equals("tan") || s.equals("sqrt");
    }

    private boolean isOperator(String s) {
        return PRECEDENCE.containsKey(s);
    }

    private double evalRPN(java.util.List<String> rpn) throws Exception {
        Stack<Double> stack = new Stack<>();
        for (String token : rpn) {
            if (isNumber(token)) {
                stack.push(Double.parseDouble(token));
            } else if (isFunction(token)) {
                double a = stack.pop();
                double res = applyFunction(token, a);
                stack.push(res);
            } else if (isOperator(token)) {
                double b = stack.pop();
                double a = stack.pop();
                double res = applyOperator(token, a, b);
                stack.push(res);
            }
        }
        return stack.pop();
    }

    private double applyFunction(String func, double a) {
        switch (func) {
            case "sin": return Math.sin(Math.toRadians(a));
            case "cos": return Math.cos(Math.toRadians(a));
            case "tan": return Math.tan(Math.toRadians(a));
            case "sqrt": return Math.sqrt(a);
            default: throw new IllegalArgumentException("Unknown function: " + func);
        }
    }

    private double applyOperator(String op, double a, double b) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/": return b == 0 ? Double.NaN : a / b;
            case "%": return a % b;
            case "^": return Math.pow(a, b);
            default: throw new IllegalArgumentException("Unknown operator: " + op);
        }
    }
}