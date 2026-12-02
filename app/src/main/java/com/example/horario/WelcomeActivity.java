package com.example.horario;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class WelcomeActivity extends AppCompatActivity {

    private Button btnComecar;
    private TextView txtJaTenhoConta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_welcome);

        btnComecar = findViewById(R.id.btnComecar);

        txtJaTenhoConta =
                findViewById(R.id.txtJaTenhoConta);

        // BOTÃO COMEÇAR
        // ABRE A SELEÇÃO DE PERFIL

        btnComecar.setOnClickListener(v -> {

            Intent intent = new Intent(
                    WelcomeActivity.this,
                    SelecaoPerfilActivity.class
            );

            startActivity(intent);
        });

        // BOTÃO INFERIOR
        // AGORA ABRE A TELA DE CADASTRO

        txtJaTenhoConta.setOnClickListener(v -> {

            Intent intent = new Intent(
                    WelcomeActivity.this,
                    CadastroActivity.class
            );

            startActivity(intent);
        });
    }
}