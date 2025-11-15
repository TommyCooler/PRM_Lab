package com.example.se182549_calculator;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView tvInput;

    private String input = "0";
    private String operator = null;
    private double firstOperand = 0.0;
    private boolean isNewInput = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvInput = findViewById(R.id.tvInput);

        int[] ids = new int[]{
                R.id.btnC, R.id.btnPercent, R.id.btnSign, R.id.btnDivide,
                R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnMultiply,
                R.id.btn4, R.id.btn5, R.id.btn6, R.id.btnMinus,
                R.id.btn1, R.id.btn2, R.id.btn3, R.id.btnPlus,
                R.id.btnDot, R.id.btn0, R.id.btnBack, R.id.btnEquals
        };

        for (int id : ids) {
            View v = findViewById(id);
            if (v != null) v.setOnClickListener(this);
        }

        updateScreen();
    }

    @Override
    public void onClick(View v) {
        if (!(v instanceof Button)) return;
        String key = ((Button) v).getText().toString();

        switch (key) {
            case "C":
                clearAll();
                break;

            case "<":
                backspace();
                break;

            case "+/-":
                toggleSign();
                break;

            case "%":
                percent();
                break;

            case "+":
            case "-":
            case "*":
            case "/":
                setOperator(key);
                break;

            case "=":
                evaluate();
                break;

            case ".":
                addDot();
                break;

            default: // 0-9
                if (key.matches("\\d")) addDigit(key);
                break;
        }

        updateScreen();
    }

    /* ---------- Helpers ---------- */

    private void clearAll() {
        input = "0";
        operator = null;
        firstOperand = 0.0;
        isNewInput = true;
    }

    private void backspace() {
        if (isNewInput) return;
        if (input.length() <= 1 || (input.length() == 2 && input.startsWith("-"))) {
            input = "0";
            isNewInput = true;
        } else {
            input = input.substring(0, input.length() - 1);
        }
    }

    private void toggleSign() {
        if (input.equals("0")) return;
        if (input.startsWith("-")) input = input.substring(1);
        else input = "-" + input;
        isNewInput = false;
    }

    private void percent() {
        double val = parse(input);
        val = val / 100.0;
        input = format(val);
        isNewInput = true;
    }

    private void setOperator(String op) {
        // Nếu đang có phép trước và người dùng nhập tiếp phép → tính tạm
        if (operator != null && !isNewInput) {
            evaluate();
        }
        firstOperand = parse(input);
        operator = op;
        isNewInput = true;
    }

    private void evaluate() {
        if (operator == null) return;
        double second = parse(input);
        double result = calculate(firstOperand, second, operator);
        input = format(result);
        operator = null;
        firstOperand = result;
        isNewInput = true;
    }

    private void addDot() {
        if (isNewInput) {
            input = "0.";
            isNewInput = false;
            return;
        }
        if (!input.contains(".")) input += ".";
    }

    private void addDigit(String d) {
        if (isNewInput || input.equals("0")) {
            input = d;
            isNewInput = false;
        } else {
            input += d;
        }
    }

    private void updateScreen() {
        tvInput.setText(input);
    }

    private double parse(String s) {
        try {
            return Double.parseDouble(s);
        } catch (Exception e) {
            return 0.0;
        }
    }

    private String format(double x) {
        if (Double.isNaN(x) || Double.isInfinite(x)) return "0";
        long lx = (long) x;
        if (x == lx) return String.valueOf(lx);
        DecimalFormat df = new DecimalFormat("0.##########");
        return df.format(x);
    }

    /** 2.5. Tính 4 phép cơ bản, chia 0 → 0 */
    private double calculate(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/": return (b == 0.0) ? 0.0 : a / b;
        }
        return 0.0;
    }
}