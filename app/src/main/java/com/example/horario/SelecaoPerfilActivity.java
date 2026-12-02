package com.example.horario;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.card.MaterialCardView;

public class SelecaoPerfilActivity extends AppCompatActivity {

    private ImageView btnVoltar;

    private MaterialCardView cardAluno;
    private MaterialCardView cardAdministrativo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_selecao_perfil);

        btnVoltar = findViewById(R.id.btnVoltar);

        cardAluno = findViewById(R.id.cardAluno);

        cardAdministrativo =
                findViewById(R.id.cardAdministrativo);

        // VOLTAR PARA TELA INICIAL

        btnVoltar.setOnClickListener(v -> finish());

        // PERFIL ALUNO
        // CONTINUA ABRINDO BUSCAR ESCOLA

        cardAluno.setOnClickListener(v -> {

            Intent intent = new Intent(
                    SelecaoPerfilActivity.this,
                    Buscar_escola.class
            );

            startActivity(intent);
        });

        // PERFIL ADMINISTRADOR
        // AGORA ABRE A TELA DE LOGIN

        cardAdministrativo.setOnClickListener(v -> {

            Intent intent = new Intent(
                    SelecaoPerfilActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);
        });
    }
}