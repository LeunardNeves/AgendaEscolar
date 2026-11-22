package com.example.horario;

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
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class GerenciarProfessores extends AppCompatActivity {

    private static final int AZUL = Color.rgb(30, 64, 175);
    private static final int TEXTO = Color.rgb(15, 23, 42);
    private static final int CINZA = Color.rgb(100, 116, 139);
    private static final int VERMELHO = Color.rgb(220, 38, 38);

    private MaterialButton btnVoltar;
    private EditText editPesquisarProfessor;
    private LinearLayout layoutProfessores;
    private TextView textTotalProfessores;

    private FirebaseFirestore db;
    private ListenerRegistration listenerProfessores;

    private final ArrayList<Map<String, Object>>
            listaProfessores = new ArrayList<>();

    private final ArrayList<Map<String, Object>>
            listaFiltradaProfessores = new ArrayList<>();

    private final Map<String, Boolean> estadoExpansao =
            new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gerenciar_professores);

        db = FirebaseFirestore.getInstance();

        btnVoltar = findViewById(R.id.btnVoltar);
        editPesquisarProfessor =
                findViewById(R.id.editPesquisarProfessor);

        layoutProfessores =
                findViewById(R.id.layoutProfessores);

        textTotalProfessores =
                findViewById(R.id.textTotalProfessores);

        btnVoltar.setOnClickListener(v -> finish());

        editPesquisarProfessor.addTextChangedListener(
                new TextWatcher() {
                    @Override
                    public void beforeTextChanged(
                            CharSequence s, int start,
                            int count, int after
                    ) {}

                    @Override
                    public void onTextChanged(
                            CharSequence s, int start,
                            int before, int count
                    ) {
                        filtrarProfessores(s.toString());
                    }

                    @Override
                    public void afterTextChanged(Editable s) {}
                }
        );

        carregarProfessores();
    }

    // =====================================================
    // FIREBASE - CARREGAR PROFESSORES
    // =====================================================
    private void carregarProfessores() {
        listenerProfessores = db.collection("grade")
                .addSnapshotListener((documentos, erro) -> {
                    if (erro != null) {
                        mensagem("Erro ao carregar: " + erro.getMessage());
                        return;
                    }

                    if (documentos == null) return;

                    listaProfessores.clear();

                    Map<String, Map<String, Object>> unicos =
                            new HashMap<>();

                    for (QueryDocumentSnapshot documento : documentos) {
                        String nome = documento.getString("Professor");

                        if (nome == null || nome.trim().isEmpty()) {
                            continue;
                        }

                        nome = nome.trim();

                        String chave = nome.toLowerCase(Locale.ROOT);

                        Map<String, String> vinculo = new HashMap<>();

                        vinculo.put("idDoc", documento.getId());
                        vinculo.put("curso",
                                valorSeguro(documento.getString("Curso")));
                        vinculo.put("disciplina",
                                valorSeguro(documento.getString("Disciplina")));
                        vinculo.put("turno",
                                valorSeguro(documento.getString("Turno")));
                        vinculo.put("dia",
                                valorSeguro(documento.getString("Dia")));
                        vinculo.put("horario",
                                valorSeguro(documento.getString("Horario")));

                        if (!unicos.containsKey(chave)) {
                            Map<String, Object> professor =
                                    new HashMap<>();

                            professor.put("nome", nome);
                            professor.put("chave", chave);

                            ArrayList<Map<String, String>> vinculos =
                                    new ArrayList<>();

                            professor.put("vinculos", vinculos);
                            unicos.put(chave, professor);
                        }

                        @SuppressWarnings("unchecked")
                        ArrayList<Map<String, String>> vinculos =
                                (ArrayList<Map<String, String>>)
                                        unicos.get(chave).get("vinculos");

                        vinculos.add(vinculo);
                    }

                    listaProfessores.addAll(unicos.values());

                    Collections.sort(listaProfessores, (a, b) ->
                            String.valueOf(a.get("nome"))
                                    .compareToIgnoreCase(
                                            String.valueOf(b.get("nome"))
                                    )
                    );

                    filtrarProfessores(
                            editPesquisarProfessor.getText().toString()
                    );
                });
    }

    // =====================================================
    // PESQUISAR PROFESSORES
    // =====================================================
    private void filtrarProfessores(String texto) {
        listaFiltradaProfessores.clear();

        String busca = texto.toLowerCase(Locale.ROOT).trim();

        for (Map<String, Object> professor : listaProfessores) {
            String nome = String.valueOf(
                    professor.get("nome")
            ).toLowerCase(Locale.ROOT);

            if (busca.isEmpty() || nome.contains(busca)) {
                listaFiltradaProfessores.add(professor);
            }
        }

        mostrarProfessoresNaTela();
    }

    // =====================================================
    // CARTÕES DOS PROFESSORES
    // =====================================================
    private void mostrarProfessoresNaTela() {
        layoutProfessores.removeAllViews();

        int total = listaFiltradaProfessores.size();

        textTotalProfessores.setText(
                total == 1 ? "1 professor" : total + " professores"
        );

        if (total == 0) {
            TextView vazio = new TextView(this);

            vazio.setText("Nenhum professor encontrado.");
            vazio.setTextColor(CINZA);
            vazio.setTextSize(14);
            vazio.setGravity(Gravity.CENTER);

            vazio.setPadding(
                    dp(20), dp(36), dp(20), dp(36)
            );

            vazio.setBackground(
                    criarFundo("#FFFFFF", "#E2E8F0", 18)
            );

            layoutProfessores.addView(vazio);
            return;
        }

        for (Map<String, Object> professor :
                listaFiltradaProfessores) {

            String nome = String.valueOf(professor.get("nome"));
            String chave = String.valueOf(professor.get("chave"));

            boolean expandido = Boolean.TRUE.equals(
                    estadoExpansao.get(chave)
            );

            @SuppressWarnings("unchecked")
            ArrayList<Map<String, String>> vinculos =
                    (ArrayList<Map<String, String>>)
                            professor.get("vinculos");

            if (vinculos == null) {
                vinculos = new ArrayList<>();
            }

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);

            card.setPadding(
                    dp(16), dp(18), dp(16), dp(16)
            );

            card.setBackground(
                    criarFundo("#FFFFFF", "#E2E8F0", 20)
            );

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            -1, -2
                    );

            cardParams.setMargins(0, 0, 0, dp(14));
            card.setLayoutParams(cardParams);

            // CABEÇALHO
            LinearLayout cabecalho = new LinearLayout(this);
            cabecalho.setOrientation(LinearLayout.HORIZONTAL);
            cabecalho.setGravity(Gravity.CENTER_VERTICAL);

            ImageView icone = new ImageView(this);
            icone.setImageResource(
                    R.drawable.ic_professor_custom
            );

            icone.setColorFilter(AZUL);

            icone.setBackground(
                    criarFundo("#DBEAFE", "#DBEAFE", 16)
            );

            icone.setPadding(
                    dp(10), dp(10), dp(10), dp(10)
            );

            LinearLayout.LayoutParams iconeParams =
                    new LinearLayout.LayoutParams(
                            dp(48), dp(48)
                    );

            iconeParams.setMargins(0, 0, dp(12), 0);
            cabecalho.addView(icone, iconeParams);

            LinearLayout areaTexto = new LinearLayout(this);
            areaTexto.setOrientation(LinearLayout.VERTICAL);

            TextView txtNome = new TextView(this);
            txtNome.setText(nome);
            txtNome.setTextColor(TEXTO);
            txtNome.setTextSize(16);
            txtNome.setTypeface(null, Typeface.BOLD);
            txtNome.setMaxLines(3);

            TextView txtQuantidade = new TextView(this);
            txtQuantidade.setText(
                    vinculos.size() == 1
                            ? "1 vínculo cadastrado"
                            : vinculos.size() + " vínculos cadastrados"
            );

            txtQuantidade.setTextColor(CINZA);
            txtQuantidade.setTextSize(12);
            txtQuantidade.setPadding(0, dp(4), 0, 0);

            areaTexto.addView(txtNome);
            areaTexto.addView(txtQuantidade);

            cabecalho.addView(
                    areaTexto,
                    new LinearLayout.LayoutParams(0, -2, 1)
            );

            ImageButton btnMenu = criarBotaoIcone(
                    R.drawable.ic_more_vertical_custom,
                    "#EFF6FF",
                    AZUL,
                    "Opções do professor"
            );

            cabecalho.addView(btnMenu);

            btnMenu.setOnClickListener(v -> {
                PopupMenu popup = new PopupMenu(
                        GerenciarProfessores.this,
                        btnMenu
                );

                popup.getMenu().add("Editar professor");
                popup.getMenu().add("Adicionar vínculo");
                popup.getMenu().add("Excluir professor");

                popup.setOnMenuItemClickListener(item -> {
                    String opcao = item.getTitle().toString();

                    switch (opcao) {
                        case "Editar professor":
                            abrirDialogEditarProfessor(nome);
                            break;

                        case "Adicionar vínculo":
                            abrirDialogAdicionarVinculo(nome);
                            break;

                        case "Excluir professor":
                            confirmarExclusaoProfessor(nome);
                            break;
                    }

                    return true;
                });

                popup.show();
            });

            card.addView(cabecalho);

            // VÍNCULOS EXPANDIDOS
            if (expandido) {
                View divisor = new View(this);
                divisor.setBackgroundColor(
                        Color.parseColor("#E2E8F0")
                );

                LinearLayout.LayoutParams divisorParams =
                        new LinearLayout.LayoutParams(-1, dp(1));

                divisorParams.setMargins(
                        0, dp(18), 0, dp(16)
                );

                card.addView(divisor, divisorParams);

                TextView tituloVinculos = new TextView(this);
                tituloVinculos.setText("Vínculos cadastrados");
                tituloVinculos.setTextColor(AZUL);
                tituloVinculos.setTextSize(14);
                tituloVinculos.setTypeface(null, Typeface.BOLD);
                tituloVinculos.setPadding(0, 0, 0, dp(12));

                card.addView(tituloVinculos);

                for (Map<String, String> vinculo : vinculos) {
                    card.addView(criarLinhaVinculo(vinculo));
                }
            }

            MaterialButton btnExpandir =
                    new MaterialButton(this);

            btnExpandir.setText(
                    expandido ? "Ocultar vínculos" : "Ver vínculos"
            );

            btnExpandir.setAllCaps(false);
            btnExpandir.setTextColor(AZUL);
            btnExpandir.setTextSize(13);
            btnExpandir.setTypeface(null, Typeface.BOLD);

            btnExpandir.setIconResource(
                    expandido
                            ? R.drawable.ic_expand_less_custom
                            : R.drawable.ic_expand_more_custom
            );

            btnExpandir.setIconTint(
                    android.content.res.ColorStateList.valueOf(AZUL)
            );

            btnExpandir.setIconPadding(dp(8));

            btnExpandir.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.parseColor("#EFF6FF")
                    )
            );

            btnExpandir.setCornerRadius(dp(14));

            LinearLayout.LayoutParams expandirParams =
                    new LinearLayout.LayoutParams(-1, dp(48));

            expandirParams.setMargins(0, dp(16), 0, 0);

            card.addView(btnExpandir, expandirParams);

            btnExpandir.setOnClickListener(v -> {
                estadoExpansao.put(chave, !expandido);
                mostrarProfessoresNaTela();
            });

            layoutProfessores.addView(card);
        }
    }

    // =====================================================
    // CARTÕES DOS VÍNCULOS
    // =====================================================
    private View criarLinhaVinculo(
            Map<String, String> vinculo
    ) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);

        card.setPadding(
                dp(14), dp(14), dp(14), dp(14)
        );

        card.setBackground(
                criarFundo("#F8FAFC", "#DBEAFE", 16)
        );

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(-1, -2);

        cardParams.setMargins(0, 0, 0, dp(12));
        card.setLayoutParams(cardParams);

        LinearLayout topo = new LinearLayout(this);
        topo.setOrientation(LinearLayout.HORIZONTAL);
        topo.setGravity(Gravity.CENTER_VERTICAL);

        TextView disciplina = new TextView(this);
        disciplina.setText(
                valorSeguro(vinculo.get("disciplina"))
        );

        disciplina.setTextColor(TEXTO);
        disciplina.setTextSize(15);
        disciplina.setTypeface(null, Typeface.BOLD);

        topo.addView(
                disciplina,
                new LinearLayout.LayoutParams(0, -2, 1)
        );

        ImageButton btnEditar = criarBotaoIcone(
                R.drawable.ic_edit_custom,
                "#DBEAFE",
                AZUL,
                "Editar vínculo"
        );

        ImageButton btnExcluir = criarBotaoIcone(
                R.drawable.ic_delete_custom,
                "#FEE2E2",
                VERMELHO,
                "Excluir vínculo"
        );

        LinearLayout.LayoutParams excluirParams =
                new LinearLayout.LayoutParams(
                        dp(42), dp(42)
                );

        excluirParams.setMargins(dp(8), 0, 0, 0);

        topo.addView(btnEditar);
        topo.addView(btnExcluir, excluirParams);

        btnEditar.setOnClickListener(
                v -> abrirDialogEditarVinculo(vinculo)
        );

        btnExcluir.setOnClickListener(
                v -> confirmarExclusaoVinculo(vinculo)
        );

        card.addView(topo);

        card.addView(
                criarLinhaInfo("Curso", vinculo.get("curso"))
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

        return card;
    }

    private TextView criarLinhaInfo(
            String titulo,
            String valor
    ) {
        TextView texto = new TextView(this);

        texto.setText(titulo + ": " + valorSeguro(valor));
        texto.setTextColor(CINZA);
        texto.setTextSize(13);
        texto.setPadding(0, dp(7), 0, 0);

        return texto;
    }

    // =====================================================
    // EDITAR PROFESSOR
    // =====================================================
    private void abrirDialogEditarProfessor(String nomeAtual) {
        LinearLayout layout = criarLayoutDialog();

        EditText editNome = criarCampoDialog(
                "Nome do professor",
                nomeAtual
        );

        layout.addView(editNome);

        mostrarDialogFormulario(
                "Editar professor",
                layout,
                "Salvar",
                () -> {
                    String novoNome =
                            editNome.getText().toString().trim();

                    if (novoNome.isEmpty()) {
                        editNome.setError("Digite o nome");
                        return false;
                    }

                    atualizarProfessor(nomeAtual, novoNome);
                    return true;
                }
        );
    }

    private void atualizarProfessor(
            String nomeAtual,
            String novoNome
    ) {
        db.collection("grade")
                .whereEqualTo("Professor", nomeAtual)
                .get()
                .addOnSuccessListener(documentos -> {
                    WriteBatch batch = db.batch();

                    for (QueryDocumentSnapshot documento : documentos) {
                        batch.update(
                                documento.getReference(),
                                "Professor",
                                novoNome
                        );
                    }

                    batch.commit()
                            .addOnSuccessListener(unused ->
                                    mensagem("Professor atualizado!")
                            )
                            .addOnFailureListener(e ->
                                    mensagem("Erro: " + e.getMessage())
                            );
                })
                .addOnFailureListener(e ->
                        mensagem("Erro: " + e.getMessage())
                );
    }

    // =====================================================
    // ADICIONAR VÍNCULO
    // =====================================================
    private void abrirDialogAdicionarVinculo(
            String nomeProfessor
    ) {
        abrirDialogVinculo(nomeProfessor, null);
    }

    private void abrirDialogEditarVinculo(
            Map<String, String> vinculo
    ) {
        abrirDialogVinculo(null, vinculo);
    }

    private void abrirDialogVinculo(
            String nomeProfessor,
            Map<String, String> vinculo
    ) {
        boolean editando = vinculo != null;

        LinearLayout layout = criarLayoutDialog();

        EditText curso = criarCampoDialog(
                "Curso",
                editando ? valorSeguro(vinculo.get("curso")) : ""
        );

        EditText disciplina = criarCampoDialog(
                "Disciplina",
                editando ? valorSeguro(vinculo.get("disciplina")) : ""
        );

        EditText turno = criarCampoDialog(
                "Turno",
                editando ? valorSeguro(vinculo.get("turno")) : ""
        );

        EditText dia = criarCampoDialog(
                "Dia",
                editando ? valorSeguro(vinculo.get("dia")) : ""
        );

        EditText horario = criarCampoDialog(
                "Horário",
                editando ? valorSeguro(vinculo.get("horario")) : ""
        );

        layout.addView(curso);
        layout.addView(disciplina);
        layout.addView(turno);
        layout.addView(dia);
        layout.addView(horario);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.addView(layout);

        mostrarDialogFormulario(
                editando ? "Editar vínculo" : "Adicionar vínculo",
                scroll,
                editando ? "Salvar" : "Adicionar",
                () -> {
                    String c = curso.getText().toString().trim();
                    String m = disciplina.getText().toString().trim();
                    String t = turno.getText().toString().trim();
                    String d = dia.getText().toString().trim();
                    String h = horario.getText().toString().trim();

                    if (c.isEmpty() || m.isEmpty() ||
                            t.isEmpty() || d.isEmpty() || h.isEmpty()) {
                        mensagem("Preencha todos os campos.");
                        return false;
                    }

                    if (editando) {
                        editarVinculo(
                                vinculo.get("idDoc"),
                                c, m, t, d, h
                        );
                    } else {
                        adicionarVinculo(
                                nomeProfessor,
                                c, m, t, d, h
                        );
                    }

                    return true;
                }
        );
    }

    private void adicionarVinculo(
            String nomeProfessor,
            String curso,
            String disciplina,
            String turno,
            String dia,
            String horario
    ) {
        DocumentReference ref =
                db.collection("grade").document();

        Map<String, Object> dados = new HashMap<>();

        dados.put("Professor", nomeProfessor);
        dados.put("Curso", curso);
        dados.put("Disciplina", disciplina);
        dados.put("Turno", turno);
        dados.put("Dia", dia);
        dados.put("Horario", horario);

        ref.set(dados)
                .addOnSuccessListener(unused ->
                        mensagem("Vínculo adicionado!")
                )
                .addOnFailureListener(e ->
                        mensagem("Erro: " + e.getMessage())
                );
    }

    private void editarVinculo(
            String idDocumento,
            String curso,
            String disciplina,
            String turno,
            String dia,
            String horario
    ) {
        if (idDocumento == null) return;

        db.collection("grade")
                .document(idDocumento)
                .update(
                        "Curso", curso,
                        "Disciplina", disciplina,
                        "Turno", turno,
                        "Dia", dia,
                        "Horario", horario
                )
                .addOnSuccessListener(unused ->
                        mensagem("Vínculo atualizado!")
                )
                .addOnFailureListener(e ->
                        mensagem("Erro: " + e.getMessage())
                );
    }

    // =====================================================
    // EXCLUIR VÍNCULO
    // =====================================================
    private void confirmarExclusaoVinculo(
            Map<String, String> vinculo
    ) {
        confirmarExclusao(
                "Excluir vínculo",
                "Deseja excluir o vínculo de " +
                        valorSeguro(vinculo.get("disciplina")) + "?",
                () -> excluirVinculo(vinculo.get("idDoc"))
        );
    }

    private void excluirVinculo(String idDocumento) {
        if (idDocumento == null) return;

        db.collection("grade")
                .document(idDocumento)
                .delete()
                .addOnSuccessListener(unused ->
                        mensagem("Vínculo excluído!")
                )
                .addOnFailureListener(e ->
                        mensagem("Erro: " + e.getMessage())
                );
    }

    // =====================================================
    // EXCLUIR PROFESSOR
    // =====================================================
    private void confirmarExclusaoProfessor(
            String nomeProfessor
    ) {
        confirmarExclusao(
                "Excluir professor",
                "Isso apagará " + nomeProfessor +
                        " e todos os vínculos cadastrados. Continuar?",
                () -> excluirProfessorCompleto(nomeProfessor)
        );
    }

    private void excluirProfessorCompleto(
            String nomeProfessor
    ) {
        db.collection("grade")
                .whereEqualTo("Professor", nomeProfessor)
                .get()
                .addOnSuccessListener(documentos -> {
                    WriteBatch batch = db.batch();

                    for (QueryDocumentSnapshot documento : documentos) {
                        batch.delete(documento.getReference());
                    }

                    batch.commit()
                            .addOnSuccessListener(unused ->
                                    mensagem("Professor excluído!")
                            )
                            .addOnFailureListener(e ->
                                    mensagem("Erro: " + e.getMessage())
                            );
                })
                .addOnFailureListener(e ->
                        mensagem("Erro: " + e.getMessage())
                );
    }

    // =====================================================
    // DIÁLOGOS CLAROS
    // =====================================================
    private interface AcaoFormulario {
        boolean executar();
    }

    private void mostrarDialogFormulario(
            String titulo,
            View conteudo,
            String textoBotao,
            AcaoFormulario acao
    ) {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(titulo)
                .setView(conteudo)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton(textoBotao, null)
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
                if (acao.executar()) {
                    dialog.dismiss();
                }
            });
        });

        dialog.show();
    }

    private void confirmarExclusao(
            String titulo,
            String mensagem,
            Runnable acao
    ) {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(titulo)
                .setMessage(mensagem)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton(
                        "Excluir",
                        (d, which) -> acao.run()
                )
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

    private LinearLayout criarLayoutDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        layout.setPadding(
                dp(22), dp(18), dp(22), dp(12)
        );

        layout.setBackgroundColor(Color.WHITE);

        return layout;
    }

    private EditText criarCampoDialog(
            String hint,
            String textoInicial
    ) {
        EditText campo = new EditText(this);

        campo.setHint(hint);

        campo.setText(
                "Não informado".equals(textoInicial)
                        ? ""
                        : textoInicial
        );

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
    // COMPONENTES VISUAIS
    // =====================================================
    private ImageButton criarBotaoIcone(
            int icone,
            String corFundo,
            int corIcone,
            String descricao
    ) {
        ImageButton botao = new ImageButton(this);

        botao.setImageResource(icone);
        botao.setColorFilter(corIcone);

        botao.setBackground(
                criarFundo(corFundo, corFundo, 12)
        );

        botao.setPadding(
                dp(10), dp(10), dp(10), dp(10)
        );

        botao.setContentDescription(descricao);

        botao.setLayoutParams(
                new LinearLayout.LayoutParams(
                        dp(42), dp(42)
                )
        );

        return botao;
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

    private String valorSeguro(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return "Não informado";
        }

        return texto;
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

    @Override
    protected void onDestroy() {
        if (listenerProfessores != null) {
            listenerProfessores.remove();
        }

        super.onDestroy();
    }
}