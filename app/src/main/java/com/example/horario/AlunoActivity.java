package com.example.horario;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.cardview.widget.CardView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class AlunoActivity extends AppCompatActivity {

    // DADOS SALVOS DO ALUNO
    private static final String PREF_ALUNO = "dados_aluno";
    private static final String KEY_CURSO = "curso";
    private static final String KEY_ANO = "ano";
    private static final String KEY_TURNO = "turno";

    // CORES DO NOVO DESIGN
    private static final int AZUL = Color.rgb(30, 64, 175);
    private static final int AZUL_ESCURO = Color.rgb(30, 58, 138);
    private static final int TEXTO = Color.rgb(15, 23, 42);
    private static final int CINZA = Color.rgb(100, 116, 139);
    private static final int BRANCO = Color.WHITE;
    private static final int FUNDO = Color.rgb(248, 250, 252);

    private String curso;
    private String ano;
    private String turno;
    private String cursoCompleto;

    private TextView txtInfoAluno;
    private TextView txtTituloAviso;
    private TextView txtDescricaoAviso;
    private TextView txtDataAviso;

    private ImageView warn;
    private ImageView btnVoltarAluno;

    private CardView cardSegunda;
    private CardView cardTerca;
    private CardView cardQuarta;
    private CardView cardQuinta;
    private CardView cardSexta;
    private CardView cardAviso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_aluno);

        receberOuCarregarDadosSalvos();

        inicializarComponentes();

        configurarTela();

        configurarCliques();

        carregarAviso();
    }

    // =====================================================
    // RECEBER OU RECUPERAR DADOS DO ALUNO
    // =====================================================
    private void receberOuCarregarDadosSalvos() {

        curso = getIntent().getStringExtra("curso");
        ano = getIntent().getStringExtra("ano");
        turno = getIntent().getStringExtra("turno");

        if (curso != null && ano != null && turno != null
                && !curso.trim().isEmpty()
                && !ano.trim().isEmpty()
                && !turno.trim().isEmpty()) {

            curso = curso.trim();
            ano = ano.trim();
            turno = turno.trim();

            salvarFiltroAluno(curso, ano, turno);

        } else {

            SharedPreferences preferences =
                    getSharedPreferences(PREF_ALUNO, MODE_PRIVATE);

            curso = preferences.getString(KEY_CURSO, "");
            ano = preferences.getString(KEY_ANO, "");
            turno = preferences.getString(KEY_TURNO, "");
        }

        if (curso == null) curso = "";
        if (ano == null) ano = "";
        if (turno == null) turno = "";

        cursoCompleto = curso + " " + ano;
    }

    // =====================================================
    // SALVAR SELEÇÃO DO ALUNO
    // =====================================================
    private void salvarFiltroAluno(
            String curso,
            String ano,
            String turno
    ) {

        getSharedPreferences(PREF_ALUNO, MODE_PRIVATE)
                .edit()
                .putString(KEY_CURSO, curso)
                .putString(KEY_ANO, ano)
                .putString(KEY_TURNO, turno)
                .apply();
    }

    // =====================================================
    // INICIALIZAR COMPONENTES
    // =====================================================
    private void inicializarComponentes() {

        txtInfoAluno = findViewById(R.id.txtInfoAluno);

        txtTituloAviso = findViewById(R.id.txtTituloAviso);

        txtDescricaoAviso =
                findViewById(R.id.txtDescricaoAviso);

        txtDataAviso = findViewById(R.id.txtDataAviso);

        warn = findViewById(R.id.warn);

        btnVoltarAluno = findViewById(R.id.btnVoltarAluno);

        cardSegunda = findViewById(R.id.cardSegunda);
        cardTerca = findViewById(R.id.cardTerca);
        cardQuarta = findViewById(R.id.cardQuarta);
        cardQuinta = findViewById(R.id.cardQuinta);
        cardSexta = findViewById(R.id.cardSexta);
        cardAviso = findViewById(R.id.cardAviso);
    }

    // =====================================================
    // CONFIGURAR INFORMAÇÕES DA TELA
    // =====================================================
    private void configurarTela() {

        txtInfoAluno.setText(
                turno + " • " + curso + " • " + ano
        );
    }

    // =====================================================
    // CONFIGURAR CLIQUES
    // =====================================================
    private void configurarCliques() {

        btnVoltarAluno.setOnClickListener(v -> finish());

        cardSegunda.setOnClickListener(
                v -> buscarHorarioPorDia("Segunda")
        );

        cardTerca.setOnClickListener(
                v -> buscarHorarioPorDia("Terça")
        );

        cardQuarta.setOnClickListener(
                v -> buscarHorarioPorDia("Quarta")
        );

        cardQuinta.setOnClickListener(
                v -> buscarHorarioPorDia("Quinta")
        );

        cardSexta.setOnClickListener(
                v -> buscarHorarioPorDia("Sexta")
        );

        cardAviso.setOnClickListener(
                v -> carregarTodosAvisos()
        );
    }

    // =====================================================
    // CARREGAR AVISO PRINCIPAL DO FIRESTORE
    // =====================================================
    private void carregarAviso() {

        FirebaseFirestore db =
                FirebaseFirestore.getInstance();

        db.collection("avisos")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    if (queryDocumentSnapshots.isEmpty()) {

                        txtTituloAviso.setText(
                                "Nenhum aviso no momento"
                        );

                        txtDescricaoAviso.setText(
                                "Quando a secretaria publicar um aviso, ele aparecerá aqui."
                        );

                        txtDataAviso.setText("Hoje");

                        aplicarEstiloAviso(false);

                        return;
                    }

                    QueryDocumentSnapshot avisoPrioritario = null;

                    for (QueryDocumentSnapshot doc :
                            queryDocumentSnapshots) {

                        Boolean urgente =
                                doc.getBoolean("urgente");

                        if (Boolean.TRUE.equals(urgente)) {

                            avisoPrioritario = doc;

                            break;
                        }

                        avisoPrioritario = doc;
                    }

                    if (avisoPrioritario != null) {

                        String titulo =
                                avisoPrioritario.getString("titulo");

                        String descricao =
                                avisoPrioritario.getString("descricao");

                        String data =
                                avisoPrioritario.getString("data");

                        Boolean urgente =
                                avisoPrioritario.getBoolean("urgente");

                        String tipo =
                                Boolean.TRUE.equals(urgente)
                                        ? "URGENTE"
                                        : "NORMAL";

                        txtTituloAviso.setText(
                                tipo + " - " + valorSeguro(titulo)
                        );

                        txtDescricaoAviso.setText(
                                valorSeguro(descricao)
                        );

                        txtDataAviso.setText(
                                valorSeguro(data)
                        );

                        aplicarEstiloAviso(
                                Boolean.TRUE.equals(urgente)
                        );
                    }

                })
                .addOnFailureListener(e -> {

                    txtTituloAviso.setText(
                            "Erro ao carregar avisos"
                    );

                    txtDescricaoAviso.setText("");

                    txtDataAviso.setText("");

                    aplicarEstiloAviso(false);
                });
    }

    // =====================================================
    // ESTILO DO AVISO NORMAL OU URGENTE
    // =====================================================
    private void aplicarEstiloAviso(boolean urgente) {

        if (urgente) {

            cardAviso.setCardBackgroundColor(
                    Color.parseColor("#FFF1F2")
            );

            txtTituloAviso.setTextColor(
                    Color.parseColor("#B91C1C")
            );

            txtDescricaoAviso.setTextColor(
                    Color.parseColor("#7F1D1D")
            );

            txtDataAviso.setTextColor(
                    Color.parseColor("#9F1239")
            );

            warn.setImageResource(
                    R.drawable.ic_warning_custom
            );

            warn.setColorFilter(
                    Color.parseColor("#DC2626")
            );

        } else {

            cardAviso.setCardBackgroundColor(BRANCO);

            txtTituloAviso.setTextColor(AZUL_ESCURO);

            txtDescricaoAviso.setTextColor(
                    Color.parseColor("#475569")
            );

            txtDataAviso.setTextColor(
                    Color.parseColor("#94A3B8")
            );

            warn.setImageResource(
                    R.drawable.ic_info_custom
            );

            warn.setColorFilter(AZUL);
        }
    }

    // =====================================================
    // CARREGAR TODOS OS AVISOS
    // =====================================================
    private void carregarTodosAvisos() {

        FirebaseFirestore db =
                FirebaseFirestore.getInstance();

        db.collection("avisos")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    ArrayList<AvisoItem> avisos =
                            new ArrayList<>();

                    for (QueryDocumentSnapshot document :
                            queryDocumentSnapshots) {

                        String titulo =
                                document.getString("titulo");

                        String descricao =
                                document.getString("descricao");

                        String data =
                                document.getString("data");

                        Boolean urgente =
                                document.getBoolean("urgente");

                        avisos.add(
                                new AvisoItem(
                                        valorSeguro(titulo),
                                        valorSeguro(descricao),
                                        valorSeguro(data),
                                        Boolean.TRUE.equals(urgente)
                                )
                        );
                    }

                    if (avisos.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Nenhum aviso publicado.",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        mostrarDialogoAvisos(avisos);
                    }

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Erro: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // =====================================================
    // BUSCAR HORÁRIOS DE UM DIA
    // =====================================================
    private void buscarHorarioPorDia(String dia) {

        FirebaseFirestore db =
                FirebaseFirestore.getInstance();

        db.collection("grade")
                .whereEqualTo("Curso", cursoCompleto)
                .whereEqualTo("Turno", turno)
                .whereEqualTo("Dia", dia)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    ArrayList<AulaHorario> horarios =
                            new ArrayList<>();

                    for (QueryDocumentSnapshot document :
                            queryDocumentSnapshots) {

                        String horario =
                                document.getString("Horario");

                        String disciplina =
                                document.getString("Disciplina");

                        String professor =
                                document.getString("Professor");

                        horarios.add(
                                new AulaHorario(
                                        valorSeguro(horario),
                                        valorSeguro(disciplina),
                                        valorSeguro(professor)
                                )
                        );
                    }

                    if (horarios.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Nenhum horário encontrado para " + dia,
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        mostrarDialogoHorario(
                                dia,
                                horarios
                        );
                    }

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Erro: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // =====================================================
    // MOSTRAR JANELA COM TODOS OS AVISOS
    // =====================================================
    private void mostrarDialogoAvisos(
            ArrayList<AvisoItem> avisos
    ) {

        Dialog dialog = new Dialog(this);

        dialog.requestWindowFeature(
                Window.FEATURE_NO_TITLE
        );

        ScrollView scrollView =
                new ScrollView(this);

        scrollView.setFillViewport(false);

        LinearLayout container =
                new LinearLayout(this);

        container.setOrientation(
                LinearLayout.VERTICAL
        );

        container.setPadding(
                dp(22),
                dp(22),
                dp(22),
                dp(24)
        );

        container.setBackground(
                criarFundo(
                        "#F8FAFC",
                        "#E2E8F0",
                        24
                )
        );

        // CABEÇALHO
        LinearLayout topo =
                new LinearLayout(this);

        topo.setOrientation(
                LinearLayout.HORIZONTAL
        );

        topo.setGravity(
                Gravity.CENTER_VERTICAL
        );

        TextView titulo =
                new TextView(this);

        titulo.setText("Avisos escolares");

        titulo.setTextColor(TEXTO);

        titulo.setTextSize(22);

        titulo.setTypeface(
                null,
                Typeface.BOLD
        );

        topo.addView(
                titulo,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        ImageButton btnX =
                new ImageButton(this);

        btnX.setImageResource(
                R.drawable.ic_close_custom
        );

        btnX.setColorFilter(AZUL_ESCURO);

        btnX.setBackgroundColor(
                Color.TRANSPARENT
        );

        btnX.setPadding(
                dp(10),
                dp(10),
                dp(10),
                dp(10)
        );

        btnX.setContentDescription("Fechar");

        btnX.setOnClickListener(
                v -> dialog.dismiss()
        );

        topo.addView(
                btnX,
                new LinearLayout.LayoutParams(
                        dp(44),
                        dp(44)
                )
        );

        container.addView(topo);

        // CARDS DOS AVISOS
        for (AvisoItem aviso : avisos) {

            LinearLayout card =
                    new LinearLayout(this);

            card.setOrientation(
                    LinearLayout.VERTICAL
            );

            card.setPadding(
                    dp(18),
                    dp(16),
                    dp(18),
                    dp(16)
            );

            if (aviso.urgente) {

                card.setBackground(
                        criarFundo(
                                "#FFF1F2",
                                "#FECACA",
                                16
                        )
                );

            } else {

                card.setBackground(
                        criarFundo(
                                "#FFFFFF",
                                "#E2E8F0",
                                16
                        )
                );
            }

            TextView tipo =
                    new TextView(this);

            tipo.setText(
                    aviso.urgente
                            ? "URGENTE"
                            : "INFORMATIVO"
            );

            tipo.setTextColor(
                    aviso.urgente
                            ? Color.parseColor("#B91C1C")
                            : AZUL
            );

            tipo.setTextSize(12);

            tipo.setTypeface(
                    null,
                    Typeface.BOLD
            );

            TextView tituloAviso =
                    new TextView(this);

            tituloAviso.setText(aviso.titulo);

            tituloAviso.setTextColor(TEXTO);

            tituloAviso.setTextSize(17);

            tituloAviso.setTypeface(
                    null,
                    Typeface.BOLD
            );

            tituloAviso.setPadding(
                    0,
                    dp(8),
                    0,
                    dp(8)
            );

            TextView descricao =
                    new TextView(this);

            descricao.setText(
                    aviso.descricao
            );

            descricao.setTextColor(
                    Color.parseColor("#475569")
            );

            descricao.setTextSize(14);

            TextView data =
                    new TextView(this);

            data.setText(aviso.data);

            data.setTextColor(CINZA);

            data.setTextSize(12);

            data.setGravity(Gravity.END);

            data.setPadding(
                    0,
                    dp(10),
                    0,
                    0
            );

            card.addView(tipo);
            card.addView(tituloAviso);
            card.addView(descricao);
            card.addView(data);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            params.setMargins(
                    0,
                    dp(14),
                    0,
                    0
            );

            container.addView(card, params);
        }

        scrollView.addView(container);

        dialog.setContentView(scrollView);

        dialog.show();

        configurarJanela(dialog);
    }

    // =====================================================
    // MOSTRAR JANELA COM HORÁRIOS DO DIA
    // =====================================================
    private void mostrarDialogoHorario(
            String dia,
            ArrayList<AulaHorario> horarios
    ) {

        Dialog dialog = new Dialog(this);

        dialog.requestWindowFeature(
                Window.FEATURE_NO_TITLE
        );

        LinearLayout container =
                new LinearLayout(this);

        container.setOrientation(
                LinearLayout.VERTICAL
        );

        container.setPadding(
                dp(22),
                dp(22),
                dp(22),
                dp(22)
        );

        container.setBackground(
                criarFundo(
                        "#F8FAFC",
                        "#E2E8F0",
                        24
                )
        );

        // CABEÇALHO
        LinearLayout topo =
                new LinearLayout(this);

        topo.setOrientation(
                LinearLayout.HORIZONTAL
        );

        topo.setGravity(
                Gravity.CENTER_VERTICAL
        );

        TextView titulo =
                new TextView(this);

        titulo.setText(
                "Horário de " + dia
        );

        titulo.setTextColor(TEXTO);

        titulo.setTextSize(22);

        titulo.setTypeface(
                null,
                Typeface.BOLD
        );

        topo.addView(
                titulo,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        ImageButton btnX =
                new ImageButton(this);

        btnX.setImageResource(
                R.drawable.ic_close_custom
        );

        btnX.setColorFilter(
                AZUL_ESCURO
        );

        btnX.setBackgroundColor(
                Color.TRANSPARENT
        );

        btnX.setPadding(
                dp(10),
                dp(10),
                dp(10),
                dp(10)
        );

        btnX.setContentDescription("Fechar");

        btnX.setOnClickListener(
                v -> dialog.dismiss()
        );

        topo.addView(
                btnX,
                new LinearLayout.LayoutParams(
                        dp(44),
                        dp(44)
                )
        );

        container.addView(topo);

        ScrollView scrollView =
                new ScrollView(this);

        LinearLayout lista =
                new LinearLayout(this);

        lista.setOrientation(
                LinearLayout.VERTICAL
        );

        lista.setPadding(
                0,
                dp(16),
                0,
                0
        );

        // CARDS DAS AULAS
        for (AulaHorario aula : horarios) {

            LinearLayout card =
                    new LinearLayout(this);

            card.setOrientation(
                    LinearLayout.VERTICAL
            );

            card.setPadding(
                    dp(18),
                    dp(18),
                    dp(18),
                    dp(18)
            );

            card.setBackground(
                    criarFundo(
                            "#FFFFFF",
                            "#E2E8F0",
                            16
                    )
            );

            // LINHA DO HORÁRIO
            LinearLayout linhaHorario =
                    new LinearLayout(this);

            linhaHorario.setOrientation(
                    LinearLayout.HORIZONTAL
            );

            linhaHorario.setGravity(
                    Gravity.CENTER_VERTICAL
            );

            ImageView icRelogio =
                    new ImageView(this);

            icRelogio.setImageResource(
                    R.drawable.ic_clock_custom
            );

            icRelogio.setColorFilter(AZUL);

            linhaHorario.addView(
                    icRelogio,
                    new LinearLayout.LayoutParams(
                            dp(20),
                            dp(20)
                    )
            );

            TextView txtHorario =
                    new TextView(this);

            txtHorario.setText(
                    aula.horario
            );

            txtHorario.setTextColor(AZUL);

            txtHorario.setTextSize(16);

            txtHorario.setTypeface(
                    null,
                    Typeface.BOLD
            );

            txtHorario.setPadding(
                    dp(10),
                    0,
                    0,
                    0
            );

            linhaHorario.addView(
                    txtHorario
            );

            // DISCIPLINA
            TextView txtDisciplina =
                    new TextView(this);

            txtDisciplina.setText(
                    aula.disciplina
            );

            txtDisciplina.setTextColor(TEXTO);

            txtDisciplina.setTextSize(18);

            txtDisciplina.setTypeface(
                    null,
                    Typeface.BOLD
            );

            txtDisciplina.setPadding(
                    0,
                    dp(12),
                    0,
                    dp(8)
            );

            // PROFESSOR
            TextView txtProfessor =
                    new TextView(this);

            txtProfessor.setText(
                    "Professor(a): " + aula.professor
            );

            txtProfessor.setTextColor(CINZA);

            txtProfessor.setTextSize(14);

            card.addView(linhaHorario);
            card.addView(txtDisciplina);
            card.addView(txtProfessor);

            LinearLayout.LayoutParams paramsCard =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            paramsCard.setMargins(
                    0,
                    0,
                    0,
                    dp(12)
            );

            lista.addView(
                    card,
                    paramsCard
            );
        }

        scrollView.addView(lista);

        container.addView(
                scrollView,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        0,
                        1
                )
        );

        dialog.setContentView(container);

        dialog.show();

        configurarJanela(dialog);
    }

    // =====================================================
    // CONFIGURAR TAMANHO DAS JANELAS
    // =====================================================
    private void configurarJanela(Dialog dialog) {

        Window janela = dialog.getWindow();

        if (janela != null) {

            janela.setBackgroundDrawableResource(
                    android.R.color.transparent
            );

            int larguraTela =
                    getResources()
                            .getDisplayMetrics()
                            .widthPixels;

            int alturaTela =
                    getResources()
                            .getDisplayMetrics()
                            .heightPixels;

            int largura =
                    (int) (larguraTela * 0.92);

            int alturaMaxima =
                    (int) (alturaTela * 0.85);

            janela.setLayout(
                    largura,
                    WindowManager.LayoutParams.WRAP_CONTENT
            );

            janela.addFlags(
                    WindowManager.LayoutParams.FLAG_DIM_BEHIND
            );

            WindowManager.LayoutParams parametros =
                    janela.getAttributes();

            parametros.dimAmount = 0.45f;

            janela.setAttributes(parametros);

            // LIMITAR ALTURA QUANDO NECESSÁRIO
            View conteudo =
                    janela.getDecorView();

            conteudo.post(() -> {

                if (conteudo.getHeight() > alturaMaxima) {

                    janela.setLayout(
                            largura,
                            alturaMaxima
                    );
                }
            });
        }
    }

    // =====================================================
    // CRIAR FUNDO ARREDONDADO
    // =====================================================
    private GradientDrawable criarFundo(
            String corFundo,
            String corBorda,
            int raio
    ) {

        GradientDrawable fundo =
                new GradientDrawable();

        fundo.setColor(
                Color.parseColor(corFundo)
        );

        fundo.setCornerRadius(
                dp(raio)
        );

        fundo.setStroke(
                dp(1),
                Color.parseColor(corBorda)
        );

        return fundo;
    }

    // =====================================================
    // EVITAR TEXTOS NULOS
    // =====================================================
    private String valorSeguro(String texto) {

        if (texto == null ||
                texto.trim().isEmpty()) {

            return "Não informado";
        }

        return texto;
    }

    // =====================================================
    // CONVERTER DP
    // =====================================================
    private int dp(int valor) {

        return (int) (
                valor *
                        getResources()
                                .getDisplayMetrics()
                                .density
        );
    }

    // =====================================================
    // CLASSE DOS HORÁRIOS
    // =====================================================
    private static class AulaHorario {

        String horario;
        String disciplina;
        String professor;

        AulaHorario(
                String horario,
                String disciplina,
                String professor
        ) {

            this.horario = horario;
            this.disciplina = disciplina;
            this.professor = professor;
        }
    }

    // =====================================================
    // CLASSE DOS AVISOS
    // =====================================================
    private static class AvisoItem {

        String titulo;
        String descricao;
        String data;
        boolean urgente;

        AvisoItem(
                String titulo,
                String descricao,
                String data,
                boolean urgente
        ) {

            this.titulo = titulo;
            this.descricao = descricao;
            this.data = data;
            this.urgente = urgente;
        }
    }
}