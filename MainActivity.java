package com.example.mendoza_activity37;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private TextView tvDisplay;
    private TextView tvHistory;
    private String expr = "";
    private boolean justEvaluated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvDisplay = (TextView) findViewById(R.id.tvDisplay);
        tvHistory = (TextView) findViewById(R.id.tvHistory);

        int[] digitIds = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3,
                R.id.btn4, R.id.btn5, R.id.btn6,
                R.id.btn7, R.id.btn8, R.id.btn9};
        View.OnClickListener digitListener =
                v -> appendDigit(((Button) v).getText().toString());
        for (int id : digitIds) {
            findViewById(id).setOnClickListener(digitListener);
        }

        findViewById(R.id.btnDot).setOnClickListener(v -> appendDot());
        findViewById(R.id.btnMultiply).setOnClickListener(v -> pressOperator("×"));
        findViewById(R.id.btnPlus).setOnClickListener(v -> pressOperator("+"));
        findViewById(R.id.btnMinus).setOnClickListener(v -> pressOperator("-"));
        findViewById(R.id.btnSqrt).setOnClickListener(v -> pressSqrt());
        findViewById(R.id.btnEquals).setOnClickListener(v -> pressEquals());
        findViewById(R.id.btnCE).setOnClickListener(v -> clearEntry());
        findViewById(R.id.btnC).setOnClickListener(v -> clearAll());
    }

    private boolean endsWithOperator() {
        return expr.endsWith(" ");
    }

    private String lastNumber() {
        int i = expr.lastIndexOf(' ');
        return expr.substring(i + 1);
    }

    private void removeTrailingDot() {
        if (expr.endsWith(".")) {
            expr = expr.substring(0, expr.length() - 1);
        }
    }

    private void startNewIfEvaluated() {
        if (justEvaluated) {
            expr = "";
            tvHistory.setText("");
            justEvaluated = false;
        }
    }

    private void refresh() {
        tvDisplay.setText(expr);
    }

    private void appendDigit(String digit) {
        startNewIfEvaluated();
        String num = lastNumber();
        if (num.length() >= 12) {
            return;
        }
        if (num.equals("0")) {
            expr = expr.substring(0, expr.length() - 1) + digit;
        } else {
            expr = expr + digit;
        }
        refresh();
    }

    private void appendDot() {
        startNewIfEvaluated();
        String num = lastNumber();
        if (num.contains(".")) {
            return;
        }
        if (num.isEmpty()) {
            expr = expr + "0.";
        } else {
            expr = expr + ".";
        }
        refresh();
    }

    private void pressOperator(String op) {
        if (expr.isEmpty()) {
            Toast.makeText(this, "Please enter a number", Toast.LENGTH_SHORT).show();
            return;
        }
        if (justEvaluated) {
            justEvaluated = false;
            tvHistory.setText("");
        }
        if (endsWithOperator()) {
            expr = expr.substring(0, expr.length() - 3) + " " + op + " ";
        } else {
            removeTrailingDot();
            expr = expr + " " + op + " ";
        }
        refresh();
    }

    private void pressSqrt() {
        if (lastNumber().isEmpty()) {
            Toast.makeText(this, "Please enter a number", Toast.LENGTH_SHORT).show();
            return;
        }
        removeTrailingDot();
        String num = lastNumber();
        double value = Double.parseDouble(num);
        if (value < 0) {
            Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
            return;
        }
        expr = expr.substring(0, expr.length() - num.length()) + format(Math.sqrt(value));
        if (!expr.contains(" ")) {
            tvHistory.setText("√(" + format(value) + ") =");
            justEvaluated = true;
        }
        refresh();
    }

    private void pressEquals() {
        if (expr.isEmpty() || justEvaluated) {
            return;
        }
        if (endsWithOperator()) {
            expr = expr.substring(0, expr.length() - 3);
        }
        removeTrailingDot();
        if (!expr.contains(" ")) {
            refresh();
            return;
        }
        double result = evaluate(expr);
        tvHistory.setText(expr + " =");
        expr = format(result);
        justEvaluated = true;
        refresh();
    }

    private void clearEntry() {
        if (justEvaluated) {
            clearAll();
            return;
        }
        if (endsWithOperator()) {
            expr = expr.substring(0, expr.length() - 3);
        } else {
            int i = expr.lastIndexOf(' ');
            expr = (i == -1) ? "" : expr.substring(0, i + 1);
        }
        refresh();
    }

    private void clearAll() {
        expr = "";
        justEvaluated = false;
        tvHistory.setText("");
        refresh();
    }

    private double evaluate(String expression) {
        String[] t = expression.trim().split(" ");
        ArrayList<Double> nums = new ArrayList<>();
        ArrayList<String> ops = new ArrayList<>();
        nums.add(Double.parseDouble(t[0]));
        for (int i = 1; i + 1 < t.length; i += 2) {
            String op = t[i];
            double n = Double.parseDouble(t[i + 1]);
            if (op.equals("×")) {
                nums.set(nums.size() - 1, nums.get(nums.size() - 1) * n);
            } else {
                ops.add(op);
                nums.add(n);
            }
        }
        double result = nums.get(0);
        for (int i = 0; i < ops.size(); i++) {
            if (ops.get(i).equals("+")) {
                result = result + nums.get(i + 1);
            } else {
                result = result - nums.get(i + 1);
            }
        }
        return result;
    }

    private String format(double d) {
        d = Math.round(d * 100000000d) / 100000000d;
        if (d == (long) d) {
            return String.valueOf((long) d);
        }
        return String.valueOf(d);
    }
}