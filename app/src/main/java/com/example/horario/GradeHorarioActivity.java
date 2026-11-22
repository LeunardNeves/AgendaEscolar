package com.example.horario;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class GradeHorarioActivity extends AppCompatActivity {

    private static final int AZUL = Color.rgb(30, 64, 175);
    private static final int TEXTO = Color.rgb(15, 23, 42);
    private static final int CINZA = Color.rgb(100, 116, 139);
    private static final int VERMELHO = Color.rgb(220, 38, 38);

    private MaterialButton btnVoltar, btnMenu;
    private EditText editPesquisar;
    private LinearLayout layoutDias, layoutHorarios;
    private FirebaseFirestore db;

    private String diaSelecionado = "SEG";
    private String textoPesquisa = "";
    private int versaoConsulta = 0;

    private final String[] dias = {
            "SEG", "TER", "QUA", "QUI", "SEX"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grade_horario);

        db = FirebaseFirestore.getInstance();

        btnVoltar = findViewById(R.id.btnVoltar);
        btnMenu = findViewById(R.id.btnMenu);
        editPesquisar = findViewById(R.id.editPesquisar);
        layoutDias = findViewById(R.id.layoutDias);
        layoutHorarios = findViewById(R.id.layoutHorarios);

        btnVoltar.setOnClickListener(v -> finish());

        btnMenu.setOnClickListener(v -> {
            Intent intent = new Intent(
                    GradeHorarioActivity.this,
                    novo_horario.class
            );
            startActivity(intent);
        });

        editPesquisar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after
            ) {}

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count
            ) {
                textoPesquisa = s.toString()
                        .trim()
                        .toLowerCase(Locale.ROOT);

                carregarGrade();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        criarBotoesDias();
        carregarGrade();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarGrade();
    }

    // =====================================================
    // FILTROS DOS DIAS
    // =====================================================
    private void criarBotoesDias() {
        layoutDias.removeAllViews();

        for (String dia : dias) {
            TextView botao = new TextView(this);

            botao.setText(dia);
            botao.setGravity(Gravity.CENTER);
            botao.setTextSize(14);
            botao.setTypeface(null, Typeface.BOLD);

            boolean selecionado = dia.equals(diaSelecionado);

            botao.setTextColor(
                    selecionado ? Color.WHITE : AZUL
            );

            botao.setBackground(
                    selecionado
                            ? criarFundo("#1E40AF", "#1E40AF", 16)
                            : criarFundo("#EFF6FF", "#BFDBFE", 16)
            );

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            dp(72), dp(50)
                    );

            params.setMargins(0, 0, dp(10), 0);

            layoutDias.addView(botao, params);

            botao.setOnClickListener(v -> {
                diaSelecionado = dia;
                criarBotoesDias();
                carregarGrade();
            });
        }
    }

    // =====================================================
    // CARREGAR GRADE DO FIREBASE
    // =====================================================
    private void carregarGrade() {
        final int consultaAtual = ++versaoConsulta;

        layoutHorarios.removeAllViews();

        db.collection("grade")
                .get()
                .addOnSuccessListener(documentos -> {
                    if (consultaAtual != versaoConsulta ||
                            isFinishing() || isDestroyed()) {
                        return;
                    }

                    ArrayList<Map<String, String>> lista =
                            new ArrayList<>();

                    for (QueryDocumentSnapshot doc : documentos) {
                        String dia = pegarCampo(
                                doc, "Dia", "dia",
                                "diaSemana", "DiaSemana"
                        );

                        if (!diaPertenceAoSelecionado(dia)) {
                            continue;
                        }

                        String disciplina = pegarCampo(
                                doc, "Disciplina", "disciplina",
                                "materia", "Materia"
                        );

                        String professor = pegarCampo(
                                doc, "Professor", "professor",
                                "professorNome", "ProfessorNome"
                        );

                        if (!textoPesquisa.isEmpty()) {
                            String buscaDisciplina =
                                    disciplina.toLowerCase(Locale.ROOT);

                            String buscaProfessor =
                                    professor.toLowerCase(Locale.ROOT);

                            if (!buscaDisciplina.contains(textoPesquisa)
                                    && !buscaProfessor.contains(textoPesquisa)) {
                                continue;
                            }
                        }

                        Map<String, String> item = new HashMap<>();

                        item.put("id", doc.getId());
                        item.put("Dia", dia);
                        item.put("Horario", pegarCampo(
                                doc, "Horario", "horario"
                        ));
                        item.put("Disciplina", disciplina);
                        item.put("Professor", professor);
                        item.put("Sala", pegarCampo(
                                doc, "Sala", "sala"
                        ));

                        lista.add(item);
                    }

                    Collections.sort(lista, (a, b) ->
                            valorSeguro(a.get("Horario"))
                                    .compareToIgnoreCase(
                                            valorSeguro(b.get("Horario"))
                                    )
                    );

                    layoutHorarios.removeAllViews();

                    if (lista.isEmpty()) {
                        mostrarMensagemVazia();
                        return;
                    }

                    for (Map<String, String> item : lista) {
                        criarCardHorario(item);
                    }
                })
                .addOnFailureListener(e -> {
                    if (consultaAtual == versaoConsulta) {
                        mensagem("Erro ao carregar grade: " +
                                e.getMessage());
                    }
                });
    }

    private void mostrarMensagemVazia() {
        TextView vazio = new TextView(this);

        vazio.setText(
                textoPesquisa.isEmpty()
                        ? "Nenhum horário cadastrado para esse dia."
                        : "Nenhum resultado encontrado."
        );

        vazio.setTextColor(CINZA);
        vazio.setTextSize(14);
        vazio.setGravity(Gravity.CENTER);

        vazio.setPadding(
                dp(20), dp(38), dp(20), dp(38)
        );

        vazio.setBackground(
                criarFundo("#FFFFFF", "#E2E8F0", 18)
        );

        layoutHorarios.addView(vazio);
    }

    // =====================================================
    // CARTÃO DO HORÁRIO
    // =====================================================
    private void criarCardHorario(Map<String, String> item) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);

        card.setPadding(
                dp(16), dp(16), dp(16), dp(16)
        );

        card.setBackground(
                criarFundo("#FFFFFF", "#E2E8F0", 20)
        );

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(-1, -2);

        cardParams.setMargins(0, 0, 0, dp(14));
        card.setLayoutParams(cardParams);

        // CABEÇALHO DO CARTÃO
        LinearLayout topo = new LinearLayout(this);
        topo.setOrientation(LinearLayout.HORIZONTAL);
        topo.setGravity(Gravity.CENTER_VERTICAL);

        ImageView icone = new ImageView(this);
        icone.setImageResource(R.drawable.ic_clock_custom);
        icone.setColorFilter(AZUL);

        icone.setBackground(
                criarFundo("#DBEAFE", "#DBEAFE", 14)
        );

        icone.setPadding(
                dp(10), dp(10), dp(10), dp(10)
        );

        LinearLayout.LayoutParams iconeParams =
                new LinearLayout.LayoutParams(
                        dp(46), dp(46)
                );

        iconeParams.setMargins(0, 0, dp(12), 0);
        topo.addView(icone, iconeParams);

        LinearLayout textos = new LinearLayout(this);
        textos.setOrientation(LinearLayout.VERTICAL);

        TextView disciplina = new TextView(this);
        disciplina.setText(
                valorSeguro(item.get("Disciplina"))
        );

        disciplina.setTextColor(TEXTO);
        disciplina.setTextSize(16);
        disciplina.setTypeface(null, Typeface.BOLD);
        disciplina.setMaxLines(3);

        TextView horario = new TextView(this);
        horario.setText(
                valorSeguro(item.get("Horario"))
        );

        horario.setTextColor(AZUL);
        horario.setTextSize(14);
        horario.setTypeface(null, Typeface.BOLD);
        horario.setPadding(0, dp(5), 0, 0);

        textos.addView(disciplina);
        textos.addView(horario);

        topo.addView(
                textos,
                new LinearLayout.LayoutParams(0, -2, 1)
        );

        ImageButton btnOpcoes = new ImageButton(this);
        btnOpcoes.setImageResource(
                R.drawable.ic_more_vertical_custom
        );

        btnOpcoes.setColorFilter(AZUL);

        btnOpcoes.setBackground(
                criarFundo("#EFF6FF", "#EFF6FF", 12)
        );

        btnOpcoes.setPadding(
                dp(10), dp(10), dp(10), dp(10)
        );

        btnOpcoes.setContentDescription("Opções do horário");

        topo.addView(
                btnOpcoes,
                new LinearLayout.LayoutParams(
                        dp(42), dp(42)
                )
        );

        btnOpcoes.setOnClickListener(
                v -> mostrarMenuCard(btnOpcoes, item)
        );

        card.addView(topo);

        View divisor = new View(this);
        divisor.setBackgroundColor(
                Color.parseColor("#E2E8F0")
        );

        LinearLayout.LayoutParams divisorParams =
                new LinearLayout.LayoutParams(-1, dp(1));

        divisorParams.setMargins(
                0, dp(16), 0, dp(12)
        );

        card.addView(divisor, divisorParams);

        card.addView(criarLinhaInfo(
                "Professor", item.get("Professor")
        ));

        card.addView(criarLinhaInfo(
                "Sala", item.get("Sala")
        ));

        card.addView(criarLinhaInfo(
                "Dia", item.get("Dia")
        ));

        layoutHorarios.addView(card);
    }

    private TextView criarLinhaInfo(
            String titulo, String valor
    ) {
        TextView texto = new TextView(this);

        texto.setText(
                titulo + ": " + valorSeguro(valor)
        );

        texto.setTextColor(CINZA);
        texto.setTextSize(13);
        texto.setPadding(0, dp(7), 0, 0);

        return texto;
    }

    // =====================================================
    // MENU EDITAR / EXCLUIR
    // =====================================================
    private void mostrarMenuCard(
            ImageButton botao,
            Map<String, String> item
    ) {
        PopupMenu menu = new PopupMenu(this, botao);

        menu.getMenu().add("Editar");
        menu.getMenu().add("Excluir");

        menu.setOnMenuItemClickListener(opcao -> {
            if (opcao.getTitle().toString().equals("Editar")) {
                abrirDialogoEditar(item);
            } else {
                confirmarExclusao(item.get("id"));
            }

            return true;
        });

        menu.show();
    }

    // =====================================================
    // EDITAR HORÁRIO
    // =====================================================
    private void abrirDialogoEditar(Map<String, String> item) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        layout.setPadding(
                dp(20), dp(18), dp(20), dp(10)
        );

        layout.setBackgroundColor(Color.WHITE);

        EditText editDia = criarEditText(
                "Dia", item.get("Dia")
        );

        EditText editHorario = criarEditText(
                "Horário", item.get("Horario")
        );

        EditText editDisciplina = criarEditText(
                "Disciplina", item.get("Disciplina")
        );

        EditText editProfessor = criarEditText(
                "Professor", item.get("Professor")
        );

        EditText editSala = criarEditText(
                "Sala", item.get("Sala")
        );

        layout.addView(editDia);
        layout.addView(editHorario);
        layout.addView(editDisciplina);
        layout.addView(editProfessor);
        layout.addView(editSala);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Editar horário")
                .setView(scroll)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Salvar", null)
                .create();

        dialog.setOnShowListener(unused -> {
            dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            ).setTextColor(AZUL);

            dialog.getButton(
                    AlertDialog.BUTTON_NEGATIVE
            ).setTextColor(CINZA);

            dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener(v -> {
                String dia = editDia.getText().toString().trim();
                String horario = editHorario.getText().toString().trim();
                String disciplina =
                        editDisciplina.getText().toString().trim();
                String professor =
                        editProfessor.getText().toString().trim();
                String sala = editSala.getText().toString().trim();

                if (dia.isEmpty() || horario.isEmpty()
                        || disciplina.isEmpty() || professor.isEmpty()) {
                    mensagem("Preencha dia, horário, disciplina e professor.");
                    return;
                }

                Map<String, Object> dados = new HashMap<>();

                dados.put("Dia", dia);
                dados.put("Horario", horario);
                dados.put("Disciplina", disciplina);
                dados.put("Professor", professor);
                dados.put("Sala", sala);

                String id = item.get("id");

                if (id == null || id.isEmpty()) {
                    mensagem("Horário sem identificação.");
                    return;
                }

                dialog.getButton(
                        AlertDialog.BUTTON_POSITIVE
                ).setEnabled(false);

                db.collection("grade")
                        .document(id)
                        .update(dados)
                        .addOnSuccessListener(resultado -> {
                            mensagem("Horário atualizado!");
                            dialog.dismiss();
                            carregarGrade();
                        })
                        .addOnFailureListener(e -> {
                            mensagem("Erro ao editar: " + e.getMessage());

                            dialog.getButton(
                                    AlertDialog.BUTTON_POSITIVE
                            ).setEnabled(true);
                        });
            });
        });

        dialog.show();
    }

    // =====================================================
    // EXCLUIR HORÁRIO
    // =====================================================
    private void confirmarExclusao(String id) {
        if (id == null || id.isEmpty()) {
            mensagem("Horário sem identificação.");
            return;
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Excluir horário")
                .setMessage(
                        "Tem certeza que deseja excluir esse horário?"
                )
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (d, which) -> {
                    db.collection("grade")
                            .document(id)
                            .delete()
                            .addOnSuccessListener(resultado -> {
                                mensagem("Horário excluído!");
                                carregarGrade();
                            })
                            .addOnFailureListener(e ->
                                    mensagem("Erro ao excluir: " +
                                            e.getMessage())
                            );
                })
                .create();

        dialog.setOnShowListener(unused -> {
            dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            ).setTextColor(VERMELHO);

            dialog.getButton(
                    AlertDialog.BUTTON_NEGATIVE
            ).setTextColor(CINZA);
        });

        dialog.show();
    }

    // =====================================================
    // CAMPOS DOS DIÁLOGOS
    // =====================================================
    private EditText criarEditText(
            String hint, String valor
    ) {
        EditText campo = new EditText(this);

        campo.setHint(hint);
        campo.setText(valor == null ? "" : valor);

        campo.setTextColor(TEXTO);
        campo.setHintTextColor(
                Color.parseColor("#94A3B8")
        );

        campo.setSingleLine(true);

        campo.setBackground(
                criarFundo("#F8FAFC", "#CBD5E1", 12)
        );

        campo.setPadding(
                dp(14), dp(10), dp(14), dp(10)
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        -1, dp(54)
                );

        params.setMargins(0, 0, 0, dp(12));
        campo.setLayoutParams(params);

        return campo;
    }

    // =====================================================
    // FUNÇÕES AUXILIARES
    // =====================================================
    private String pegarCampo(
            QueryDocumentSnapshot documento,
            String... nomes
    ) {
        for (String nome : nomes) {
            Object valor = documento.get(nome);

            if (valor != null) {
                return valor.toString();
            }
        }

        return "";
    }

    private boolean diaPertenceAoSelecionado(String dia) {
        if (dia == null) return false;

        String valor = dia.toUpperCase(Locale.ROOT);

        switch (diaSelecionado) {
            case "SEG":
                return valor.contains("SEG");

            case "TER":
                return valor.contains("TER");

            case "QUA":
                return valor.contains("QUA");

            case "QUI":
                return valor.contains("QUI");

            case "SEX":
                return valor.contains("SEX");

            default:
                return false;
        }
    }

    private String valorSeguro(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return "Não informado";
        }

        return valor;
    }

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

    private void mensagem(String texto) {
        Toast.makeText(
                this,
                texto,
                Toast.LENGTH_SHORT
        ).show();
    }

    private int dp(int valor) {
        return (int) (
                valor * getResources()
                        .getDisplayMetrics().density
        );
    }
}