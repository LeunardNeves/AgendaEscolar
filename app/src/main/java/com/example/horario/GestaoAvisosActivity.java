package com.example.horario;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class GestaoAvisosActivity extends AppCompatActivity {

    private static final int AZUL = Color.rgb(30, 64, 175);
    private static final int TEXTO = Color.rgb(15, 23, 42);
    private static final int CINZA = Color.rgb(100, 116, 139);
    private static final int VERMELHO = Color.rgb(220, 38, 38);

    private EditText editTitulo, editAviso, editBuscarAviso;
    private RadioButton radioNormal, radioUrgente;
    private LinearLayout layoutListaAvisos;
    private TextView textTotalAvisos;

    private MaterialButton btnPublicar, btnVoltar;
    private MaterialButton btnFechar, btnIrPainel;

    private final FirebaseFirestore db =
            FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestao_avisos);

        inicializarComponentes();
        configurarRadioButtons();
        configurarEventos();
        carregarAvisosPublicados("");
    }

    // =====================================================
    // COMPONENTES
    // =====================================================
    private void inicializarComponentes() {
        editTitulo = findViewById(R.id.editTitulo);
        editAviso = findViewById(R.id.editAviso);
        editBuscarAviso = findViewById(R.id.editBuscarAviso);

        radioNormal = findViewById(R.id.radioNormal);
        radioUrgente = findViewById(R.id.radioUrgente);

        btnPublicar = findViewById(R.id.btnPublicar);
        btnVoltar = findViewById(R.id.btnVoltar);
        btnFechar = findViewById(R.id.btnFechar);
        btnIrPainel = findViewById(R.id.btnIrPainel);

        layoutListaAvisos =
                findViewById(R.id.layoutListaAvisos);

        textTotalAvisos =
                findViewById(R.id.textTotalAvisos);
    }

    // =====================================================
    // EVENTOS
    // =====================================================
    private void configurarEventos() {
        btnPublicar.setOnClickListener(v -> publicarAviso());

        btnVoltar.setOnClickListener(v -> finish());
        btnFechar.setOnClickListener(v -> finish());

        // Retorna à SecretariaActivity anterior,
        // evitando criar outra instância do painel.
        btnIrPainel.setOnClickListener(v -> finish());

        editBuscarAviso.addTextChangedListener(
                new TextWatcher() {
                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after
                    ) {}

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count
                    ) {
                        carregarAvisosPublicados(s.toString());
                    }

                    @Override
                    public void afterTextChanged(Editable s) {}
                }
        );
    }

    // =====================================================
    // CORES DOS RADIOBUTTONS
    // =====================================================
    private void configurarRadioButtons() {
        radioNormal.setButtonTintList(
                criarCoresSelecao(AZUL)
        );

        radioUrgente.setButtonTintList(
                criarCoresSelecao(VERMELHO)
        );

        radioNormal.setChecked(true);
    }

    private ColorStateList criarCoresSelecao(int cor) {
        return new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_checked},
                        new int[]{}
                },
                new int[]{
                        cor,
                        Color.parseColor("#94A3B8")
                }
        );
    }

    // =====================================================
    // PUBLICAR AVISO
    // =====================================================
    private void publicarAviso() {
        String titulo =
                editTitulo.getText().toString().trim();

        String descricao =
                editAviso.getText().toString().trim();

        if (titulo.isEmpty()) {
            editTitulo.setError("Digite o título");
            editTitulo.requestFocus();
            return;
        }

        if (descricao.isEmpty()) {
            editAviso.setError("Digite a descrição");
            editAviso.requestFocus();
            return;
        }

        boolean urgente = radioUrgente.isChecked();

        String dataAtual = new SimpleDateFormat(
                "dd/MM/yyyy HH:mm",
                Locale.getDefault()
        ).format(new Date());

        HashMap<String, Object> aviso = new HashMap<>();
        aviso.put("titulo", titulo);
        aviso.put("descricao", descricao);
        aviso.put("data", dataAtual);
        aviso.put("urgente", urgente);
        aviso.put("timestamp", System.currentTimeMillis());

        btnPublicar.setEnabled(false);
        btnPublicar.setText("Publicando...");

        db.collection("avisos")
                .add(aviso)
                .addOnSuccessListener(documentReference -> {
                    btnPublicar.setEnabled(true);
                    btnPublicar.setText("Publicar aviso");

                    Toast.makeText(
                            this,
                            "Aviso publicado com sucesso!",
                            Toast.LENGTH_SHORT
                    ).show();

                    editTitulo.setText("");
                    editAviso.setText("");
                    radioNormal.setChecked(true);

                    carregarAvisosPublicados(
                            editBuscarAviso.getText().toString()
                    );
                })
                .addOnFailureListener(e -> {
                    btnPublicar.setEnabled(true);
                    btnPublicar.setText("Publicar aviso");

                    Toast.makeText(
                            this,
                            "Erro: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // =====================================================
    // LISTAR E PESQUISAR AVISOS
    // =====================================================
    private void carregarAvisosPublicados(String filtro) {
        db.collection("avisos")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(documentos -> {
                    // Ignora resultados de buscas antigas
                    // quando o usuário já digitou outro filtro.
                    String filtroAtual =
                            editBuscarAviso.getText().toString();

                    if (!filtroAtual.equals(filtro)) {
                        return;
                    }

                    layoutListaAvisos.removeAllViews();

                    int total = documentos.size();

                    textTotalAvisos.setText(
                            total == 1
                                    ? "1 aviso"
                                    : total + " avisos"
                    );

                    String busca = filtro.toLowerCase(
                            Locale.ROOT
                    ).trim();

                    int encontrados = 0;

                    for (QueryDocumentSnapshot documento :
                            documentos) {

                        String titulo =
                                documento.getString("titulo");

                        String descricao =
                                documento.getString("descricao");

                        String data =
                                documento.getString("data");

                        Boolean urgente =
                                documento.getBoolean("urgente");

                        if (!busca.isEmpty()) {
                            String tituloBusca =
                                    titulo == null
                                            ? ""
                                            : titulo.toLowerCase(
                                            Locale.ROOT
                                    );

                            if (!tituloBusca.contains(busca)) {
                                continue;
                            }
                        }

                        encontrados++;

                        criarCardAviso(
                                documento.getId(),
                                valorSeguro(titulo),
                                valorSeguro(descricao),
                                valorSeguro(data),
                                Boolean.TRUE.equals(urgente)
                        );
                    }

                    if (encontrados == 0) {
                        mostrarListaVazia(
                                busca.isEmpty()
                                        ? "Nenhum aviso publicado ainda."
                                        : "Nenhum aviso encontrado."
                        );
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Erro ao carregar avisos: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    private void mostrarListaVazia(String mensagem) {
        TextView vazio = new TextView(this);

        vazio.setText(mensagem);
        vazio.setTextColor(CINZA);
        vazio.setTextSize(14);
        vazio.setGravity(Gravity.CENTER);

        vazio.setPadding(
                dp(20), dp(32), dp(20), dp(32)
        );

        vazio.setBackground(
                criarFundo("#FFFFFF", "#E2E8F0", 18)
        );

        layoutListaAvisos.addView(vazio);
    }

    // =====================================================
    // CARTÕES DOS AVISOS
    // =====================================================
    private void criarCardAviso(
            String id,
            String titulo,
            String descricao,
            String data,
            boolean urgente
    ) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);

        card.setPadding(
                dp(18), dp(18), dp(18), dp(16)
        );

        card.setBackground(
                criarFundo(
                        urgente ? "#FFF7F7" : "#FFFFFF",
                        urgente ? "#FECACA" : "#E2E8F0",
                        18
                )
        );

        LinearLayout.LayoutParams paramsCard =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        paramsCard.setMargins(0, 0, 0, dp(14));
        card.setLayoutParams(paramsCard);

        TextView tipo = new TextView(this);
        tipo.setText(urgente ? "URGENTE" : "NORMAL");
        tipo.setTextSize(12);
        tipo.setTypeface(null, Typeface.BOLD);

        tipo.setTextColor(
                urgente ? VERMELHO : AZUL
        );

        tipo.setBackground(
                criarFundo(
                        urgente ? "#FEE2E2" : "#DBEAFE",
                        urgente ? "#FECACA" : "#BFDBFE",
                        12
                )
        );

        tipo.setPadding(
                dp(12), dp(6), dp(12), dp(6)
        );

        // A etiqueta ocupa somente a largura necessária.
        LinearLayout linhaTipo = new LinearLayout(this);
        linhaTipo.setOrientation(LinearLayout.HORIZONTAL);
        linhaTipo.addView(tipo);

        TextView txtTitulo = new TextView(this);
        txtTitulo.setText(titulo);
        txtTitulo.setTextColor(TEXTO);
        txtTitulo.setTextSize(17);
        txtTitulo.setTypeface(null, Typeface.BOLD);
        txtTitulo.setPadding(0, dp(14), 0, dp(8));

        TextView txtDescricao = new TextView(this);
        txtDescricao.setText(descricao);
        txtDescricao.setTextColor(
                Color.parseColor("#475569")
        );
        txtDescricao.setTextSize(14);

        TextView txtData = new TextView(this);
        txtData.setText("Publicado em: " + data);
        txtData.setTextColor(CINZA);
        txtData.setTextSize(12);
        txtData.setPadding(0, dp(12), 0, 0);

        LinearLayout linhaBotoes =
                new LinearLayout(this);

        linhaBotoes.setOrientation(
                LinearLayout.HORIZONTAL
        );

        linhaBotoes.setGravity(Gravity.END);
        linhaBotoes.setPadding(0, dp(14), 0, 0);

        ImageButton btnEditar = criarBotaoIcone(
                R.drawable.ic_edit_custom,
                "#DBEAFE",
                AZUL,
                "Editar aviso"
        );

        ImageButton btnExcluir = criarBotaoIcone(
                R.drawable.ic_delete_custom,
                "#FEE2E2",
                VERMELHO,
                "Excluir aviso"
        );

        btnEditar.setOnClickListener(v ->
                abrirDialogEditar(
                        id, titulo, descricao, urgente
                )
        );

        btnExcluir.setOnClickListener(v ->
                confirmarExclusao(id)
        );

        linhaBotoes.addView(btnEditar);
        linhaBotoes.addView(btnExcluir);

        card.addView(linhaTipo);
        card.addView(txtTitulo);
        card.addView(txtDescricao);
        card.addView(txtData);
        card.addView(linhaBotoes);

        layoutListaAvisos.addView(card);
    }

    // =====================================================
    // BOTÕES DE EDITAR E EXCLUIR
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
                criarFundo(corFundo, corFundo, 14)
        );

        botao.setPadding(
                dp(10), dp(10), dp(10), dp(10)
        );

        botao.setContentDescription(descricao);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        dp(44), dp(44)
                );

        params.setMargins(dp(8), 0, 0, 0);
        botao.setLayoutParams(params);

        return botao;
    }

    // =====================================================
    // JANELA DE EDIÇÃO
    // =====================================================
    private void abrirDialogEditar(
            String id,
            String tituloAtual,
            String descricaoAtual,
            boolean urgenteAtual
    ) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        layout.setPadding(
                dp(22), dp(14), dp(22), dp(8)
        );

        EditText editTituloDialog = criarCampoDialog(
                "Título", tituloAtual, false
        );

        EditText editDescricaoDialog = criarCampoDialog(
                "Descrição", descricaoAtual, true
        );

        RadioGroup grupo = new RadioGroup(this);
        grupo.setOrientation(RadioGroup.HORIZONTAL);

        RadioButton normal = new RadioButton(this);
        normal.setText("Normal");
        normal.setTextColor(TEXTO);
        normal.setButtonTintList(criarCoresSelecao(AZUL));
        normal.setId(android.view.View.generateViewId());

        RadioButton urgente = new RadioButton(this);
        urgente.setText("Urgente");
        urgente.setTextColor(TEXTO);
        urgente.setButtonTintList(
                criarCoresSelecao(VERMELHO)
        );
        urgente.setId(android.view.View.generateViewId());

        grupo.addView(normal);
        grupo.addView(urgente);

        grupo.check(
                urgenteAtual
                        ? urgente.getId()
                        : normal.getId()
        );

        layout.addView(editTituloDialog);
        layout.addView(editDescricaoDialog);
        layout.addView(grupo);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Editar aviso")
                .setView(layout)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Salvar", null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            ).setTextColor(AZUL);

            dialog.getButton(
                    AlertDialog.BUTTON_NEGATIVE
            ).setTextColor(CINZA);

            dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener(v -> {

                String novoTitulo = editTituloDialog
                        .getText().toString().trim();

                String novaDescricao = editDescricaoDialog
                        .getText().toString().trim();

                if (novoTitulo.isEmpty()) {
                    editTituloDialog.setError(
                            "Digite o título"
                    );
                    editTituloDialog.requestFocus();
                    return;
                }

                if (novaDescricao.isEmpty()) {
                    editDescricaoDialog.setError(
                            "Digite a descrição"
                    );
                    editDescricaoDialog.requestFocus();
                    return;
                }

                editarAviso(
                        id,
                        novoTitulo,
                        novaDescricao,
                        urgente.isChecked()
                );

                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private EditText criarCampoDialog(
            String hint,
            String texto,
            boolean multiline
    ) {
        EditText campo = new EditText(this);

        campo.setHint(hint);
        campo.setText(texto);
        campo.setTextColor(TEXTO);

        campo.setHintTextColor(
                Color.parseColor("#94A3B8")
        );

        campo.setBackground(
                criarFundo("#F8FAFC", "#CBD5E1", 12)
        );

        campo.setPadding(
                dp(14), dp(12), dp(14), dp(12)
        );

        if (multiline) {
            campo.setMinLines(3);
            campo.setGravity(Gravity.TOP);
            campo.setInputType(
                    android.text.InputType.TYPE_CLASS_TEXT |
                            android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
            );
        } else {
            campo.setSingleLine(true);
        }

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        multiline ? dp(120) : dp(54)
                );

        params.setMargins(0, 0, 0, dp(14));
        campo.setLayoutParams(params);

        return campo;
    }

    // =====================================================
    // ATUALIZAR AVISO NO FIRESTORE
    // =====================================================
    private void editarAviso(
            String id,
            String titulo,
            String descricao,
            boolean urgente
    ) {
        db.collection("avisos")
                .document(id)
                .update(
                        "titulo", titulo,
                        "descricao", descricao,
                        "urgente", urgente
                )
                .addOnSuccessListener(unused -> {
                    Toast.makeText(
                            this,
                            "Aviso atualizado!",
                            Toast.LENGTH_SHORT
                    ).show();

                    carregarAvisosPublicados(
                            editBuscarAviso.getText().toString()
                    );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Erro ao editar: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    // =====================================================
    // CONFIRMAR EXCLUSÃO
    // =====================================================
    private void confirmarExclusao(String id) {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Excluir aviso")
                .setMessage(
                        "Tem certeza que deseja excluir este aviso?"
                )
                .setNegativeButton("Cancelar", null)
                .setPositiveButton(
                        "Excluir",
                        (d, which) -> excluirAviso(id)
                )
                .create();

        dialog.setOnShowListener(d -> {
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
    // EXCLUIR AVISO DO FIRESTORE
    // =====================================================
    private void excluirAviso(String id) {
        db.collection("avisos")
                .document(id)
                .delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(
                            this,
                            "Aviso excluído!",
                            Toast.LENGTH_SHORT
                    ).show();

                    carregarAvisosPublicados(
                            editBuscarAviso.getText().toString()
                    );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Erro ao excluir: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    // =====================================================
    // UTILITÁRIOS VISUAIS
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

    private String valorSeguro(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return "Não informado";
        }
        return texto;
    }

    private int dp(int valor) {
        return (int) (
                valor * getResources()
                        .getDisplayMetrics().density
        );
    }
}