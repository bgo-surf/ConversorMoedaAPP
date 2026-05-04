package com.example.conversordolar;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.*;

import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Scanner;

public class MainActivity extends AppCompatActivity {

    EditText valor;
    TextView resultado, cotacao;
    Switch switchMoeda;

    double cotacaoAtual = 5.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        valor = findViewById(R.id.valor);
        resultado = findViewById(R.id.resultado);
        cotacao = findViewById(R.id.cotacao);
        switchMoeda = findViewById(R.id.switchMoeda);
        Button btn = findViewById(R.id.btnConverter);


        buscarCotacao();

        btn.setOnClickListener(v -> converter());


        switchMoeda.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                switchMoeda.setText("USD → BRL");
            } else {
                switchMoeda.setText("BRL → USD");
            }
        });
    }

    private void buscarCotacao() {

        new Thread(() -> {
            try {
                URL url = new URL("https://api.exchangerate-api.com/v4/latest/USD");

                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.connect();

                InputStream is = conn.getInputStream();
                Scanner scanner = new Scanner(is).useDelimiter("\\A");

                String resposta = scanner.hasNext() ? scanner.next() : "";

                JSONObject json = new JSONObject(resposta);
                JSONObject rates = json.getJSONObject("rates");

                cotacaoAtual = rates.getDouble("BRL");

                runOnUiThread(() ->
                        cotacao.setText("Cotação: " + cotacaoAtual)
                );

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Erro na internet", Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }

    private void converter() {
        try {
            double valorDigitado = Double.parseDouble(valor.getText().toString());

            NumberFormat formatoBRL = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
            NumberFormat formatoUSD = NumberFormat.getCurrencyInstance(Locale.US);

            if (switchMoeda.isChecked()) {
                // USD → BRL
                double resultadoFinal = valorDigitado * cotacaoAtual;
                resultado.setText(formatoBRL.format(resultadoFinal));

            } else {
                // BRL → USD
                double resultadoFinal = valorDigitado / cotacaoAtual;
                resultado.setText(formatoUSD.format(resultadoFinal));
            }

        } catch (Exception e) {
            Toast.makeText(this, "Digite um valor válido", Toast.LENGTH_SHORT).show();
        }
    }
    private void converterRealParaDolar() {
        try {
            double valorDigitado = Double.parseDouble(valor.getText().toString());

            double resultadoFinal = valorDigitado / cotacaoAtual;
            NumberFormat formatoUSD = NumberFormat.getCurrencyInstance(Locale.US);
            resultado.setText(formatoUSD.format(resultadoFinal));




        } catch (Exception e) {
            Toast.makeText(this, "Digite um valor válido", Toast.LENGTH_SHORT).show();
        }
    }

}