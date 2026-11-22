package com.example.horario;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.cardview.widget.CardView;

public class SecretariaActivity extends AppCompatActivity {

    private CardView cardAvisos;
    private CardView cardHorarios;
    private CardView cardProfessores;
    private CardView cardGerenciarProfessores;
    private CardView cardAlterarSenha;

    private Button btnSair;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_secretaria);

        inicializarComponentes();

        configurarEventos();
    }

    // =====================================================
    // INICIALIZAR COMPONENTES
    // =====================================================
    private void inicializarComponentes() {

        cardAvisos =
                findViewById(R.id.cardAvisos);

        cardHorarios =
                findViewById(R.id.cardHorarios);

        cardProfessores =
                findViewById(R.id.cardProfessores);

        cardGerenciarProfessores =
                findViewById(R.id.cardGerenciarProfessores);

        cardAlterarSenha =
                findViewById(R.id.cardAlterarSenha);

        btnSair =
                findViewById(R.id.btnSair);
    }

    // =====================================================
    // CONFIGURAR CLIQUES
    // =====================================================
    private void configurarEventos() {

        // GESTÃO DE AVISOS
        cardAvisos.setOnClickListener(v -> {

            abrirTela(GestaoAvisosActivity.class);
        });

        // CADASTRAR PROFESSOR
        cardProfessores.setOnClickListener(v -> {

            abrirTela(CadastroProfessorActivity.class);
        });

        // GERENCIAR PROFESSORES
        cardGerenciarProfessores.setOnClickListener(v -> {

            abrirTela(GerenciarProfessores.class);
        });

        // HORÁRIOS E TURMAS
        cardHorarios.setOnClickListener(v -> {

            abrirTela(GradeHorarioActivity.class);
        });

        // ALTERAR SENHA
        cardAlterarSenha.setOnClickListener(v -> {

            abrirTela(AlterarSenhaActivity.class);
        });

        // SAIR DO PAINEL
        btnSair.setOnClickListener(v -> {

            finish();
        });
    }

    // =====================================================
    // ABRIR OUTRA TELA
    // =====================================================
    private void abrirTela(Class<?> destino) {

        Intent intent = new Intent(
                SecretariaActivity.this,
                destino
        );

        startActivity(intent);
    }
}