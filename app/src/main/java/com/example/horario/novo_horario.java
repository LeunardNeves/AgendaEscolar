package com.example.horario;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class novo_horario extends AppCompatActivity {

    // ==========================================
    // CORES DO APLICATIVO
    // ==========================================

    private static final int AZUL =
            Color.rgb(30, 64, 175);

    private static final int CINZA =
            Color.rgb(100, 116, 139);

    // ==========================================
    // FIREBASE
    // ==========================================

    private FirebaseFirestore db;

    // ==========================================
    // COMPONENTES
    // ==========================================

    private LinearLayout layoutDiaSemana;
    private LinearLayout layoutInicio;
    private LinearLayout layoutTermino;
    private LinearLayout layoutCurso;
    private LinearLayout layoutDisciplina;
    private LinearLayout layoutProfessor;

    private TextView txtDiaSemana;
    private TextView txtInicio;
    private TextView txtTermino;
    private TextView txtCurso;
    private TextView txtDisciplina;
    private TextView txtProfessor;

    private MaterialButton btnVoltar;
    private MaterialButton btnSalvarHorario;

    // ==========================================
    // OPÇÕES DOS CAMPOS
    // ==========================================

    private final String[] dias = {
            "Segunda",
            "Terça",
            "Quarta",
            "Quinta",
            "Sexta"
    };

    private final String[] horariosInicio = {
            "07:30",
            "08:20",
            "09:30",
            "10:20",
            "10:50",
            "13:30",
            "14:20",
            "15:10",
            "16:00",
            "19:00",
            "20:00"
    };

    private final String[] horariosTermino = {
            "08:20",
            "09:10",
            "10:20",
            "11:10",
            "11:30",
            "14:20",
            "15:10",
            "16:00",
            "17:00",
            "20:00",
            "21:00"
    };

    private final String[] cursos = {
            "Computação Gráfica 2024",
            "Guia de Turismo",
            "Enfermagem",
            "Administração",
            "Informática"
    };

    private final String[] disciplinas = {
            "Animação de Computador II",
            "Computação Gráfica",
            "Desenho Técnico",
            "Geografia",
            "Modelagem 3D",
            "Banco de Dados",
            "Desenvolvimento Web",
            "Lógica de Programação",
            "Redes de Computadores"
    };

    private final String[] professores = {
            "Adrielle Veras",
            "Adrielle",
            "Alessandra",
            "Prof. Alan Turing",
            "Profª. Ada Lovelace",
            "Prof. Grace Hopper"
    };

    // ==========================================
    // INICIAR ACTIVITY
    // ==========================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_novo_horario);

        db = FirebaseFirestore.getInstance();

        inicializarComponentes();

        configurarEventos();
    }

    // ==========================================
    // INICIALIZAR COMPONENTES
    // ==========================================

    private void inicializarComponentes() {

        layoutDiaSemana =
                findViewById(R.id.layoutDiaSemana);

        layoutInicio =
                findViewById(R.id.layoutInicio);

        layoutTermino =
                findViewById(R.id.layoutTermino);

        layoutCurso =
                findViewById(R.id.layoutCurso);

        layoutDisciplina =
                findViewById(R.id.layoutDisciplina);

        layoutProfessor =
                findViewById(R.id.layoutProfessor);

        txtDiaSemana =
                findViewById(R.id.txtDiaSemana);

        txtInicio =
                findViewById(R.id.txtInicio);

        txtTermino =
                findViewById(R.id.txtTermino);

        txtCurso =
                findViewById(R.id.txtCurso);

        txtDisciplina =
                findViewById(R.id.txtDisciplina);

        txtProfessor =
                findViewById(R.id.txtProfessor);

        btnVoltar =
                findViewById(R.id.btnVoltar);

        btnSalvarHorario =
                findViewById(R.id.btnSalvarHorario);
    }

    // ==========================================
    // CONFIGURAR CLIQUES
    // ==========================================

    private void configurarEventos() {

        btnVoltar.setOnClickListener(v -> finish());

        layoutDiaSemana.setOnClickListener(v ->
                mostrarDialogo(
                        txtDiaSemana,
                        "Selecione o dia da semana",
                        dias
                )
        );

        layoutInicio.setOnClickListener(v ->
                mostrarDialogo(
                        txtInicio,
                        "Horário de início",
                        horariosInicio
                )
        );

        layoutTermino.setOnClickListener(v ->
                mostrarDialogo(
                        txtTermino,
                        "Horário de término",
                        horariosTermino
                )
        );

        layoutCurso.setOnClickListener(v ->
                mostrarDialogo(
                        txtCurso,
                        "Selecione o curso",
                        cursos
                )
        );

        layoutDisciplina.setOnClickListener(v ->
                mostrarDialogo(
                        txtDisciplina,
                        "Selecione a disciplina",
                        disciplinas
                )
        );

        layoutProfessor.setOnClickListener(v ->
                mostrarDialogo(
                        txtProfessor,
                        "Selecione o professor",
                        professores
                )
        );

        btnSalvarHorario.setOnClickListener(v ->
                salvarHorarioFirebase()
        );
    }

    // ==========================================
    // MOSTRAR OPÇÕES DE SELEÇÃO
    // ==========================================

    private void mostrarDialogo(
            TextView campoTexto,
            String titulo,
            String[] itens
    ) {

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(titulo)
                .setItems(itens, (d, which) -> {

                    campoTexto.setText(itens[which]);

                    campoTexto.setTextColor(
                            Color.rgb(15, 23, 42)
                    );

                })
                .setNegativeButton("Cancelar", null)
                .create();

        dialog.setOnShowListener(unused -> {

            dialog.getButton(
                    AlertDialog.BUTTON_NEGATIVE
            ).setTextColor(CINZA);

        });

        dialog.show();
    }

    // ==========================================
    // VALIDAR E SALVAR NO FIREBASE
    // ==========================================

    private void salvarHorarioFirebase() {

        String dia =
                txtDiaSemana.getText().toString().trim();

        String inicio =
                txtInicio.getText().toString().trim();

        String termino =
                txtTermino.getText().toString().trim();

        String curso =
                txtCurso.getText().toString().trim();

        String disciplina =
                txtDisciplina.getText().toString().trim();

        String professor =
                txtProfessor.getText().toString().trim();

        // ======================================
        // VALIDAR DIA
        // ======================================

        if (dia.isEmpty()
                || dia.equals("Selecione o dia da semana")) {

            mensagem("Selecione o dia da semana.");
            return;
        }

        // ======================================
        // VALIDAR INÍCIO
        // ======================================

        if (inicio.isEmpty()
                || inicio.equals("Selecione o horário de início")) {

            mensagem("Selecione o horário de início.");
            return;
        }

        // ======================================
        // VALIDAR TÉRMINO
        // ======================================

        if (termino.isEmpty()
                || termino.equals("Selecione o horário de término")) {

            mensagem("Selecione o horário de término.");
            return;
        }

        // ======================================
        // VALIDAR ORDEM DOS HORÁRIOS
        // ======================================

        if (termino.compareTo(inicio) <= 0) {

            mensagem(
                    "O horário de término deve ser depois do início."
            );

            return;
        }

        // ======================================
        // VALIDAR CURSO
        // ======================================

        if (curso.isEmpty()
                || curso.equals("Selecione o curso")) {

            mensagem("Selecione o curso.");
            return;
        }

        // ======================================
        // VALIDAR DISCIPLINA
        // ======================================

        if (disciplina.isEmpty()
                || disciplina.equals("Selecione a disciplina")) {

            mensagem("Selecione a disciplina.");
            return;
        }

        // ======================================
        // VALIDAR PROFESSOR
        // ======================================

        if (professor.isEmpty()
                || professor.equals("Selecione o professor")) {

            mensagem("Selecione o professor.");
            return;
        }

        // ======================================
        // PREPARAR DADOS
        // ======================================

        String horarioCompleto =
                inicio + "-" + termino;

        String turno =
                descobrirTurno(inicio);

        Map<String, Object> dados =
                new HashMap<>();

        dados.put("Curso", curso);
        dados.put("Dia", dia);
        dados.put("Disciplina", disciplina);
        dados.put("Horario", horarioCompleto);
        dados.put("Professor", professor);
        dados.put("Turno", turno);

        // ======================================
        // SALVAR
        // ======================================

        btnSalvarHorario.setEnabled(false);

        btnSalvarHorario.setText("Salvando...");

        db.collection("grade")
                .add(dados)
                .addOnSuccessListener(documentReference -> {

                    mensagem(
                            "Horário cadastrado com sucesso!"
                    );

                    restaurarBotao();

                    finish();

                })
                .addOnFailureListener(e -> {

                    restaurarBotao();

                    Toast.makeText(
                            this,
                            "Erro ao salvar horário: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                });
    }

    // ==========================================
    // IDENTIFICAR TURNO
    // ==========================================

    private String descobrirTurno(String inicio) {

        if (inicio.startsWith("07")
                || inicio.startsWith("08")
                || inicio.startsWith("09")
                || inicio.startsWith("10")
                || inicio.startsWith("11")) {

            return "Manhã";
        }

        if (inicio.startsWith("12")
                || inicio.startsWith("13")
                || inicio.startsWith("14")
                || inicio.startsWith("15")
                || inicio.startsWith("16")
                || inicio.startsWith("17")) {

            return "Tarde";
        }

        if (inicio.startsWith("18")
                || inicio.startsWith("19")
                || inicio.startsWith("20")
                || inicio.startsWith("21")
                || inicio.startsWith("22")) {

            return "Noite";
        }

        return "Não informado";
    }

    // ==========================================
    // RESTAURAR BOTÃO
    // ==========================================

    private void restaurarBotao() {

        btnSalvarHorario.setEnabled(true);

        btnSalvarHorario.setText("Salvar horário");
    }

    // ==========================================
    // MOSTRAR MENSAGENS
    // ==========================================

    private void mensagem(String texto) {

        Toast.makeText(
                this,
                texto,
                Toast.LENGTH_SHORT
        ).show();
    }
}