package com.example.horario;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

public class SelecaoPerfilActivity extends AppCompatActivity {

    private ImageView btnVoltar;
    private MaterialCardView cardAluno;
    private MaterialCardView cardAdministrativo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_selecao_perfil);

        // INICIALIZAR COMPONENTES
        btnVoltar = findViewById(R.id.btnVoltar);

        cardAluno = findViewById(R.id.cardAluno);

        cardAdministrativo =
                findViewById(R.id.cardAdministrativo);

        // BOTÃO VOLTAR
        btnVoltar.setOnClickListener(v -> {
            finish();
        });

        // PERFIL ALUNO
        cardAluno.setOnClickListener(v -> {

            Intent intent = new Intent(
                    SelecaoPerfilActivity.this,
                    Buscar_escola.class
            );

            startActivity(intent);
        });

        // PERFIL ADMINISTRATIVO
        cardAdministrativo.setOnClickListener(v -> {

            Intent intent = new Intent(
                    SelecaoPerfilActivity.this,
                    CadastroActivity.class
            );

            startActivity(intent);
        });
    }
}