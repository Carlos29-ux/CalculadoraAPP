package com.conce.calculadoraapp;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvInput, tvResult, tvHistory;
    private String currentInput = "";
    private String operator = "";
    private double firstValue = Double.NaN;
    private DecimalFormat decimalFormat;
    private String historyLog = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Forzar punto decimal para evitar errores de conversión
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        decimalFormat = new DecimalFormat("#.##########", symbols);

        tvInput = findViewById(R.id.tvInput);
        tvResult = findViewById(R.id.tvResult);
        tvHistory = findViewById(R.id.tvHistory);

        setNumberListeners();
        setOperatorListeners();
        setFunctionListeners();
    }

    private void setNumberListeners() {
        int[] numberIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot
        };

        View.OnClickListener listener = v -> {
            MaterialButton btn = (MaterialButton) v;
            String text = btn.getText().toString();
            if (text.equals(".") && currentInput.contains(".")) return;
            if (currentInput.equals("0") && !text.equals(".")) currentInput = "";
            currentInput += text;
            tvResult.setText(currentInput);
        };

        for (int id : numberIds) findViewById(id).setOnClickListener(listener);
    }

    private void setOperatorListeners() {
        int[] operatorIds = {R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply, R.id.btnDivide};

        View.OnClickListener listener = v -> {
            if (!currentInput.isEmpty()) {
                if (!Double.isNaN(firstValue)) {
                    calculate();
                } else {
                    firstValue = Double.parseDouble(currentInput);
                }
                MaterialButton btn = (MaterialButton) v;
                operator = btn.getText().toString();
                tvInput.setText(String.format("%s %s", decimalFormat.format(firstValue), operator));
                currentInput = "";
            }
        };

        for (int id : operatorIds) findViewById(id).setOnClickListener(listener);

        findViewById(R.id.btnEquals).setOnClickListener(v -> {
            if (!currentInput.isEmpty() && !Double.isNaN(firstValue)) {
                String operationText = tvInput.getText().toString() + " " + currentInput;
                calculate();
                String resultText = tvResult.getText().toString();
                historyLog = operationText + " = " + resultText + "\n" + historyLog;
                tvHistory.setText(historyLog);
                tvInput.setText("");
                operator = "";
                firstValue = Double.NaN;
                currentInput = resultText;
            }
        });
    }

    private void setFunctionListeners() {
        findViewById(R.id.btnAC).setOnClickListener(v -> {
            currentInput = "";
            firstValue = Double.NaN;
            operator = "";
            tvInput.setText("");
            tvResult.setText("0");
        });

        findViewById(R.id.btnDelete).setOnClickListener(v -> {
            if (!currentInput.isEmpty()) {
                currentInput = currentInput.substring(0, currentInput.length() - 1);
                tvResult.setText(currentInput.isEmpty() ? "0" : currentInput);
            }
        });

        // LÓGICA DE PORCENTAJE
        findViewById(R.id.btnPercent).setOnClickListener(v -> {
            if (!currentInput.isEmpty()) {
                double tempValue = Double.parseDouble(currentInput);
                if (!Double.isNaN(firstValue)) {
                    // Si ya hay una operacion (ej: 45.50 + 7%), calcula el 7% de 45.50
                    tempValue = (firstValue * tempValue) / 100;
                } else {
                    // Si es un numero solo (ej: 100%), lo hace 1.0
                    tempValue = tempValue / 100;
                }
                currentInput = decimalFormat.format(tempValue);
                tvResult.setText(currentInput);
            }
        });

        findViewById(R.id.btnPlusMinus).setOnClickListener(v -> {
            if (!currentInput.isEmpty() && !currentInput.equals("0")) {
                double val = Double.parseDouble(currentInput) * -1;
                currentInput = decimalFormat.format(val);
                tvResult.setText(currentInput);
            }
        });
    }

    private void calculate() {
        if (!Double.isNaN(firstValue) && !currentInput.isEmpty()) {
            double secondValue = Double.parseDouble(currentInput);
            switch (operator) {
                case "+": firstValue += secondValue; break;
                case "−": firstValue -= secondValue; break;
                case "×": firstValue *= secondValue; break;
                case "÷":
                    if (secondValue != 0) firstValue /= secondValue;
                    else {
                        tvResult.setText("Error");
                        firstValue = Double.NaN;
                        currentInput = "";
                        return;
                    }
                    break;
            }
            tvResult.setText(decimalFormat.format(firstValue));
            currentInput = decimalFormat.format(firstValue);
        }
    }
}