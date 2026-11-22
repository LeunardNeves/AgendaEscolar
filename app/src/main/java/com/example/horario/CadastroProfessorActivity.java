package com.example.horario;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class CadastroProfessorActivity extends AppCompatActivity {

    private static final int AZUL = Color.rgb(30, 64, 175);
    private static final int AZUL_ESCURO = Color.rgb(30, 58, 138);
    private static final int TEXTO = Color.rgb(15, 23, 42);
    private static final int CINZA = Color.rgb(100, 116, 139);
    private static final int VERMELHO = Color.rgb(220, 38, 38);

    private EditText editNomeProfessor;

    private MaterialAutoCompleteTextView
            dropCurso, dropMateria, dropTurno, dropDia, dropHorario;

    private MaterialButton
            btnVoltar, btnAdicionarVinculo, btnSalvar;

    private LinearLayout layoutVinculos;
    private TextView textTotalVinculos;

    private FirebaseFirestore db;

    private final ArrayList<String> listaCursos = new ArrayList<>();
    private final ArrayList<String> listaMaterias = new ArrayList<>();
    private final ArrayList<String> listaTurnos = new ArrayList<>();
    private final ArrayList<String> listaDias = new ArrayList<>();
    private final ArrayList<String> listaHorarios = new ArrayList<>();

    private final ArrayList<Map<String, String>>
            vinculosAdicionados = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_professor);

        db = FirebaseFirestore.getInstance();

        inicializarComponentes();
        configurarEventos();
        carregarDadosFirebase();
        mostrarVinculosNaTela();
    }

    // =====================================================
    // COMPONENTES
    // =====================================================
    private void inicializarComponentes() {
        editNomeProfessor = findViewById(R.id.editNomeProfessor);

        dropCurso = findViewById(R.id.dropCurso);
        dropMateria = findViewById(R.id.dropMateria);
        dropTurno = findViewById(R.id.dropTurno);
        dropDia = findViewById(R.id.dropDia);
        dropHorario = findViewById(R.id.dropHorario);

        btnVoltar = findViewById(R.id.btnVoltar);
        btnAdicionarVinculo = findViewById(R.id.btnAdicionarVinculo);
        btnSalvar = findViewById(R.id.btnSalvarProfessor);

        layoutVinculos = findViewById(R.id.layoutVinculos);
        textTotalVinculos = findViewById(R.id.textTotalVinculos);
    }

    // =====================================================
    // CLIQUES
    // =====================================================
    private void configurarEventos() {
        btnVoltar.setOnClickListener(v -> finish());

        btnAdicionarVinculo.setOnClickListener(
                v -> adicionarVinculo()
        );

        btnSalvar.setOnClickListener(
                v -> salvarNaGrade()
        );
    }

    // =====================================================
    // BUSCAR OPÇÕES NO FIREBASE
    // =====================================================
    private void carregarDadosFirebase() {
        db.collection("grade")
                .get()
                .addOnSuccessListener(documentos -> {
                    listaCursos.clear();
                    listaMaterias.clear();
                    listaTurnos.clear();
                    listaDias.clear();
                    listaHorarios.clear();

                    for (QueryDocumentSnapshot documento : documentos) {
                        adicionarSeNaoExiste(
                                listaCursos,
                                documento.getString("Curso")
                        );

                        adicionarSeNaoExiste(
                                listaMaterias,
                                documento.getString("Disciplina")
                        );

                        adicionarSeNaoExiste(
                                listaTurnos,
                                documento.getString("Turno")
                        );

                        adicionarSeNaoExiste(
                                listaDias,
                                documento.getString("Dia")
                        );

                        adicionarSeNaoExiste(
                                listaHorarios,
                                documento.getString("Horario")
                        );
                    }

                    Collections.sort(listaCursos);
                    Collections.sort(listaMaterias);
                    ordenarTurnos();
                    ordenarDias();
                    Collections.sort(listaHorarios);

                    configurarDropdown(dropCurso, listaCursos);
                    configurarDropdown(dropMateria, listaMaterias);
                    configurarDropdown(dropTurno, listaTurnos);
                    configurarDropdown(dropDia, listaDias);
                    configurarDropdown(dropHorario, listaHorarios);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Erro ao carregar dados: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    private void configurarDropdown(
            MaterialAutoCompleteTextView campo,
            ArrayList<String> lista
    ) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                lista
        );

        campo.setAdapter(adapter);
        campo.setThreshold(0);

        campo.setOnClickListener(v -> campo.showDropDown());

        campo.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                campo.showDropDown();
            }
        });
    }

    // =====================================================
    // ADICIONAR VÍNCULO
    // =====================================================
    private void adicionarVinculo() {
        String curso = dropCurso.getText().toString().trim();
        String materia = dropMateria.getText().toString().trim();
        String turno = dropTurno.getText().toString().trim();
        String dia = dropDia.getText().toString().trim();
        String horario = dropHorario.getText().toString().trim();

        if (curso.isEmpty()) {
            Toast.makeText(this,
                    "Selecione ou digite o curso/ano.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (materia.isEmpty()) {
            Toast.makeText(this,
                    "Selecione ou digite a disciplina.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (turno.isEmpty()) {
            Toast.makeText(this,
                    "Selecione ou digite o turno.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (dia.isEmpty()) {
            Toast.makeText(this,
                    "Selecione ou digite o dia.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (horario.isEmpty()) {
            Toast.makeText(this,
                    "Selecione ou digite o horário.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        for (Map<String, String> vinculo : vinculosAdicionados) {
            if (curso.equalsIgnoreCase(vinculo.get("curso"))
                    && materia.equalsIgnoreCase(vinculo.get("materia"))
                    && turno.equalsIgnoreCase(vinculo.get("turno"))
                    && dia.equalsIgnoreCase(vinculo.get("dia"))
                    && horario.equalsIgnoreCase(vinculo.get("horario"))) {

                Toast.makeText(this,
                        "Esse vínculo já foi adicionado.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Map<String, String> vinculo = new HashMap<>();
        vinculo.put("curso", curso);
        vinculo.put("materia", materia);
        vinculo.put("turno", turno);
        vinculo.put("dia", dia);
        vinculo.put("horario", horario);

        vinculosAdicionados.add(vinculo);

        limparCamposVinculo();
        mostrarVinculosNaTela();

        Toast.makeText(
                this,
                "Vínculo adicionado!",
                Toast.LENGTH_SHORT
        ).show();
    }

    // =====================================================
    // MOSTRAR VÍNCULOS COM O NOVO DESIGN
    // =====================================================
    private void mostrarVinculosNaTela() {
        layoutVinculos.removeAllViews();

        int total = vinculosAdicionados.size();

        textTotalVinculos.setText(
                total == 1 ? "1 vínculo" : total + " vínculos"
        );

        if (total == 0) {
            TextView vazio = new TextView(this);

            vazio.setText(
                    "Nenhum vínculo adicionado ainda.\n" +
                            "Preencha os campos e toque em Adicionar vínculo."
            );

            vazio.setTextColor(CINZA);
            vazio.setTextSize(14);
            vazio.setGravity(Gravity.CENTER);

            vazio.setPadding(
                    dp(18), dp(28), dp(18), dp(28)
            );

            vazio.setBackground(
                    criarFundo("#F8FAFC", "#E2E8F0", 16)
            );

            layoutVinculos.addView(vazio);
            return;
        }

        for (int i = 0; i < total; i++) {
            final int posicao = i;

            Map<String, String> vinculo =
                    vinculosAdicionados.get(i);

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);

            card.setPadding(
                    dp(16), dp(16), dp(16), dp(16)
            );

            card.setBackground(
                    criarFundo("#FFFFFF", "#E2E8F0", 16)
            );

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            cardParams.setMargins(0, 0, 0, dp(14));
            card.setLayoutParams(cardParams);

            // CABEÇALHO DO VÍNCULO
            LinearLayout topo = new LinearLayout(this);
            topo.setOrientation(LinearLayout.HORIZONTAL);
            topo.setGravity(Gravity.CENTER_VERTICAL);

            TextView numero = new TextView(this);
            numero.setText(String.valueOf(i + 1));
            numero.setTextColor(Color.WHITE);
            numero.setTextSize(16);
            numero.setTypeface(null, Typeface.BOLD);
            numero.setGravity(Gravity.CENTER);

            numero.setBackground(
                    criarFundo("#1E40AF", "#1E40AF", 14)
            );

            topo.addView(
                    numero,
                    new LinearLayout.LayoutParams(dp(42), dp(42))
            );

            TextView titulo = new TextView(this);
            titulo.setText("Vínculo adicionado");
            titulo.setTextColor(TEXTO);
            titulo.setTextSize(15);
            titulo.setTypeface(null, Typeface.BOLD);

            LinearLayout.LayoutParams tituloParams =
                    new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1
                    );

            tituloParams.setMargins(dp(12), 0, dp(8), 0);
            topo.addView(titulo, tituloParams);

            ImageView btnExcluir = new ImageView(this);

            btnExcluir.setImageResource(
                    R.drawable.ic_delete_custom
            );

            btnExcluir.setColorFilter(VERMELHO);

            btnExcluir.setBackground(
                    criarFundo("#FEE2E2", "#FEE2E2", 12)
            );

            btnExcluir.setPadding(
                    dp(10), dp(10), dp(10), dp(10)
            );

            btnExcluir.setContentDescription("Remover vínculo");
            btnExcluir.setClickable(true);
            btnExcluir.setFocusable(true);

            topo.addView(
                    btnExcluir,
                    new LinearLayout.LayoutParams(dp(44), dp(44))
            );

            btnExcluir.setOnClickListener(v -> {
                vinculosAdicionados.remove(posicao);
                mostrarVinculosNaTela();

                Toast.makeText(
                        this,
                        "Vínculo removido.",
                        Toast.LENGTH_SHORT
                ).show();
            });

            card.addView(topo);

            // INFORMAÇÕES DO VÍNCULO
            card.addView(
                    criarLinhaInfo("Disciplina", vinculo.get("materia"))
            );

            card.addView(
                    criarLinhaInfo("Curso / Ano", vinculo.get("curso"))
            );

            card.addView(
                    criarLinhaInfo("Turno", vinculo.get("turno"))
            );

            card.addView(
                    criarLinhaInfo("Dia", vinculo.get("dia"))
            );

            card.addView(
                    criarLinhaInfo("Horário", vinculo.get("horario"))
            );

            layoutVinculos.addView(card);
        }
    }

    // =====================================================
    // LINHAS DE INFORMAÇÃO
    // =====================================================
    private TextView criarLinhaInfo(String titulo, String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            valor = "Não informado";
        }

        TextView texto = new TextView(this);

        texto.setText(titulo + ": " + valor);
        texto.setTextColor(CINZA);
        texto.setTextSize(14);

        texto.setPadding(
                0, dp(10), 0, 0
        );

        texto.setSingleLine(false);

        return texto;
    }

    // =====================================================
    // SALVAR NO FIRESTORE
    // =====================================================
    private void salvarNaGrade() {
        String nomeProfessor =
                editNomeProfessor.getText().toString().trim();

        if (nomeProfessor.isEmpty()) {
            editNomeProfessor.setError(
                    "Digite o nome do professor"
            );
            editNomeProfessor.requestFocus();
            return;
        }

        if (vinculosAdicionados.isEmpty()) {
            Toast.makeText(
                    this,
                    "Adicione pelo menos um vínculo.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        btnSalvar.setEnabled(false);
        btnSalvar.setText("Salvando...");

        WriteBatch batch = db.batch();

        for (Map<String, String> vinculo : vinculosAdicionados) {
            DocumentReference gradeRef =
                    db.collection("grade").document();

            Map<String, Object> dadosGrade = new HashMap<>();

            dadosGrade.put("Curso", vinculo.get("curso"));
            dadosGrade.put("Disciplina", vinculo.get("materia"));
            dadosGrade.put("Turno", vinculo.get("turno"));
            dadosGrade.put("Dia", vinculo.get("dia"));
            dadosGrade.put("Horario", vinculo.get("horario"));
            dadosGrade.put("Professor", nomeProfessor);

            batch.set(gradeRef, dadosGrade);
        }

        batch.commit()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(
                            this,
                            "Professor salvo na grade com sucesso!",
                            Toast.LENGTH_SHORT
                    ).show();

                    limparTudo();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSalvar.setEnabled(true);
                    btnSalvar.setText("Salvar professor");

                    Toast.makeText(
                            this,
                            "Erro ao salvar: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // =====================================================
    // LIMPAR CAMPOS
    // =====================================================
    private void limparCamposVinculo() {
        dropCurso.setText("", false);
        dropMateria.setText("", false);
        dropTurno.setText("", false);
        dropDia.setText("", false);
        dropHorario.setText("", false);
    }

    private void limparTudo() {
        editNomeProfessor.setText("");
        limparCamposVinculo();
        vinculosAdicionados.clear();
        mostrarVinculosNaTela();
    }

    // =====================================================
    // LISTAS SEM DUPLICATAS
    // =====================================================
    private void adicionarSeNaoExiste(
            ArrayList<String> lista,
            String valor
    ) {
        if (valor == null || valor.trim().isEmpty()) {
            return;
        }

        String limpo = valor.trim();

        for (String item : lista) {
            if (item.equalsIgnoreCase(limpo)) {
                return;
            }
        }

        lista.add(limpo);
    }

    // =====================================================
    // ORDENAÇÃO DOS TURNOS
    // =====================================================
    private void ordenarTurnos() {
        Collections.sort(listaTurnos, (a, b) -> {
            int ordemA = ordemTurno(a);
            int ordemB = ordemTurno(b);

            if (ordemA != ordemB) {
                return Integer.compare(ordemA, ordemB);
            }

            return a.compareToIgnoreCase(b);
        });
    }

    private int ordemTurno(String turno) {
        String t = turno.toLowerCase().trim();

        if (t.contains("manhã") || t.contains("manha")) return 1;
        if (t.contains("tarde")) return 2;
        if (t.contains("noite")) return 3;

        return 4;
    }

    // =====================================================
    // ORDENAÇÃO DOS DIAS
    // =====================================================
    private void ordenarDias() {
        Collections.sort(listaDias, (a, b) -> {
            int ordemA = ordemDia(a);
            int ordemB = ordemDia(b);

            if (ordemA != ordemB) {
                return Integer.compare(ordemA, ordemB);
            }

            return a.compareToIgnoreCase(b);
        });
    }

    private int ordemDia(String dia) {
        String d = dia.toLowerCase().trim();

        if (d.contains("segunda")) return 1;
        if (d.contains("terça") || d.contains("terca")) return 2;
        if (d.contains("quarta")) return 3;
        if (d.contains("quinta")) return 4;
        if (d.contains("sexta")) return 5;
        if (d.contains("sábado") || d.contains("sabado")) return 6;
        if (d.contains("domingo")) return 7;

        return 8;
    }

    // =====================================================
    // FUNDO ARREDONDADO
    // =====================================================
    private GradientDrawable criarFundo(
            String corFundo,
            String corBorda,
            int raio
    ) {
        GradientDrawable fundo = new GradientDrawable();

        fundo.setColor(Color.parseColor(corFundo));
        fundo.setCornerRadius(dp(raio));

        fundo.setStroke(
                dp(1),
                Color.parseColor(corBorda)
        );

        return fundo;
    }

    // =====================================================
    // CONVERTER DP
    // =====================================================
    private int dp(int valor) {
        return (int) (
                valor * getResources()
                        .getDisplayMetrics().density
        );
    }
}