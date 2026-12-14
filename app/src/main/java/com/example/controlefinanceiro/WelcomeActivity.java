package com.example.controlefinanceiro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Tela inicial de apresentação do aplicativo.
 * Realiza a navegação explícita para a tela principal de movimentações ({@link MainActivity}).
 */
public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        Button btnEntrarApp = findViewById(R.id.btnEntrarApp);
        btnEntrarApp.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }
}