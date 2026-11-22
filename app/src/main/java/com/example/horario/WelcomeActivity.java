package com.example.horario;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_welcome);

        Button btnComecar = findViewById(R.id.btnComecar);

        TextView txtJaTenhoConta =
                findViewById(R.id.txtJaTenhoConta);

        // BOTÃO COMEÇAR
        btnComecar.setOnClickListener(v -> {

            Intent intent = new Intent(
                    WelcomeActivity.this,
                    SelecaoPerfilActivity.class
            );

            startActivity(intent);
        });

        // JÁ TENHO UMA CONTA
        txtJaTenhoConta.setOnClickListener(v -> {

            Intent intent = new Intent(
                    WelcomeActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);
        });
    }
}