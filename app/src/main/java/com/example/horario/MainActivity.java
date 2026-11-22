package com.example.horario;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;

public class MainActivity extends AppCompatActivity {

    // CORES DO NOVO DESIGN
    private static final int COR_TEXTO_SELECIONADO = 0xFF0F172A;
    private static final int COR_TEXTO_PADRAO = 0xFF94A3B8;

    // LISTAS UTILIZADAS NOS SELETORES
    private String[] cursos = {};
    private String[] anos = {};
    private String[] turnos = {};

    // DADOS CARREGADOS DO FIREBASE
    private final ArrayList<String> todosCursosCompletos =
            new ArrayList<>();

    private final ArrayList<String> todosTurnos =
            new ArrayList<>();

    // COMPONENTES DA TELA
    private TextView txtCurso;
    private TextView txtAno;
    private TextView txtTurno;

    private LinearLayout layoutCurso;
    private LinearLayout layoutAno;
    private LinearLayout layoutTurno;

    private Button btnContinuar;
    private ImageView btnVoltarMain;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        // CONECTAR OS COMPONENTES DO XML
        inicializarComponentes();

        // CONFIGURAR OS CLIQUES
        configurarEventos();

        // CARREGAR OS DADOS DO FIREBASE
        carregarDadosDoFirestore();
    }

    // =====================================================
    // INICIALIZAR COMPONENTES
    // =====================================================
    private void inicializarComponentes() {

        layoutCurso = findViewById(R.id.layoutCurso);

        layoutAno = findViewById(R.id.layoutAno);

        layoutTurno = findViewById(R.id.layoutTurno);

        txtCurso = findViewById(R.id.txtCurso);

        txtAno = findViewById(R.id.txtAno);

        txtTurno = findViewById(R.id.txtTurno);

        btnContinuar = findViewById(R.id.btnContinuar);

        btnVoltarMain = findViewById(R.id.btnVoltarMain);
    }

    // =====================================================
    // CONFIGURAR BOTÕES E SELETORES
    // =====================================================
    private void configurarEventos() {

        // BOTÃO VOLTAR
        btnVoltarMain.setOnClickListener(v -> finish());

        // SELECIONAR CURSO
        layoutCurso.setOnClickListener(v -> {
            mostrarDialogoCurso();
        });

        // SELECIONAR ANO/MÓDULO
        layoutAno.setOnClickListener(v -> {

            if (txtCurso.getText().toString()
                    .equals("Selecione o Curso")) {

                Toast.makeText(
                        this,
                        "Selecione o curso primeiro.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            mostrarDialogoAno();
        });

        // SELECIONAR TURNO
        layoutTurno.setOnClickListener(v -> {

            if (txtCurso.getText().toString()
                    .equals("Selecione o Curso")) {

                Toast.makeText(
                        this,
                        "Selecione o curso primeiro.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (txtAno.getText().toString()
                    .equals("Selecione o Ano/Módulo")) {

                Toast.makeText(
                        this,
                        "Selecione o ano primeiro.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            mostrarDialogoTurno();
        });

        // CONTINUAR PARA ÁREA DO ALUNO
        btnContinuar.setOnClickListener(v -> {
            validarEEntrar();
        });
    }

    // =====================================================
    // CARREGAR CURSOS DO FIRESTORE
    // =====================================================
    private void carregarDadosDoFirestore() {

        FirebaseFirestore db =
                FirebaseFirestore.getInstance();

        db.collection("grade")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    LinkedHashSet<String> listaCursos =
                            new LinkedHashSet<>();

                    todosCursosCompletos.clear();
                    todosTurnos.clear();

                    cursos = new String[]{};
                    anos = new String[]{};
                    turnos = new String[]{};

                    for (QueryDocumentSnapshot document :
                            queryDocumentSnapshots) {

                        String cursoCompleto =
                                document.getString("Curso");

                        String turno =
                                document.getString("Turno");

                        if (cursoCompleto != null &&
                                !cursoCompleto.trim().isEmpty()) {

                            String cursoLimpo =
                                    cursoCompleto.trim();

                            String nomeCurso =
                                    removerAno(cursoLimpo);

                            todosCursosCompletos.add(
                                    cursoLimpo
                            );

                            todosTurnos.add(
                                    turno == null
                                            ? ""
                                            : turno.trim()
                            );

                            if (!nomeCurso.isEmpty()) {
                                listaCursos.add(nomeCurso);
                            }
                        }
                    }

                    ArrayList<String> cursosOrdenados =
                            new ArrayList<>(listaCursos);

                    Collections.sort(cursosOrdenados);

                    cursos = cursosOrdenados.toArray(
                            new String[0]
                    );

                    if (cursos.length > 0) {

                        Toast.makeText(
                                MainActivity.this,
                                "Dados carregados com sucesso!",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        Toast.makeText(
                                MainActivity.this,
                                "Nenhum curso encontrado na coleção grade.",
                                Toast.LENGTH_LONG
                        ).show();
                    }

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            MainActivity.this,
                            "Erro Firestore: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // =====================================================
    // MOSTRAR CURSOS DISPONÍVEIS
    // =====================================================
    private void mostrarDialogoCurso() {

        if (cursos.length == 0) {

            Toast.makeText(
                    this,
                    "Aguarde, os cursos ainda estão carregando.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        AlertDialog.Builder builder =
                new AlertDialog.Builder(this);

        builder.setTitle("Selecione seu Curso");

        builder.setItems(cursos, (dialog, which) -> {

            String cursoSelecionado = cursos[which];

            txtCurso.setText(cursoSelecionado);

            txtCurso.setTextColor(
                    COR_TEXTO_SELECIONADO
            );

            // LIMPAR SELEÇÕES ANTERIORES
            txtAno.setText("Selecione o Ano/Módulo");

            txtAno.setTextColor(
                    COR_TEXTO_PADRAO
            );

            txtTurno.setText("Selecione o Turno");

            txtTurno.setTextColor(
                    COR_TEXTO_PADRAO
            );

            // FILTRAR ANOS PELO CURSO
            filtrarAnosPorCurso(cursoSelecionado);
        });

        builder.show();
    }

    // =====================================================
    // MOSTRAR ANOS/MÓDULOS DISPONÍVEIS
    // =====================================================
    private void mostrarDialogoAno() {

        if (anos.length == 0) {

            Toast.makeText(
                    this,
                    "Nenhum ano disponível para esse curso.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        AlertDialog.Builder builder =
                new AlertDialog.Builder(this);

        builder.setTitle("Selecione seu Ano/Módulo");

        builder.setItems(anos, (dialog, which) -> {

            String anoSelecionado = anos[which];

            txtAno.setText(anoSelecionado);

            txtAno.setTextColor(
                    COR_TEXTO_SELECIONADO
            );

            // LIMPAR TURNO ANTERIOR
            txtTurno.setText("Selecione o Turno");

            txtTurno.setTextColor(
                    COR_TEXTO_PADRAO
            );

            // FILTRAR TURNOS
            filtrarTurnosPorCursoEAno(
                    txtCurso.getText().toString(),
                    anoSelecionado
            );
        });

        builder.show();
    }

    // =====================================================
    // MOSTRAR TURNOS DISPONÍVEIS
    // =====================================================
    private void mostrarDialogoTurno() {

        if (turnos.length == 0) {

            Toast.makeText(
                    this,
                    "Nenhum turno disponível para esse curso e ano.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        AlertDialog.Builder builder =
                new AlertDialog.Builder(this);

        builder.setTitle("Selecione seu Turno");

        builder.setItems(turnos, (dialog, which) -> {

            txtTurno.setText(turnos[which]);

            txtTurno.setTextColor(
                    COR_TEXTO_SELECIONADO
            );
        });

        builder.show();
    }

    // =====================================================
    // FILTRAR ANOS PELO CURSO
    // =====================================================
    private void filtrarAnosPorCurso(String cursoSelecionado) {

        LinkedHashSet<String> listaAnos =
                new LinkedHashSet<>();

        for (String cursoCompleto :
                todosCursosCompletos) {

            String nomeCurso =
                    removerAno(cursoCompleto);

            String ano =
                    extrairAno(cursoCompleto);

            if (nomeCurso.equalsIgnoreCase(
                    cursoSelecionado.trim()
            ) && !ano.isEmpty()) {

                listaAnos.add(ano);
            }
        }

        ArrayList<String> anosOrdenados =
                new ArrayList<>(listaAnos);

        Collections.sort(anosOrdenados, (a, b) -> {

            try {

                return Integer.compare(
                        Integer.parseInt(a),
                        Integer.parseInt(b)
                );

            } catch (NumberFormatException e) {

                return a.compareTo(b);
            }
        });

        anos = anosOrdenados.toArray(
                new String[0]
        );

        // LIMPAR TURNOS AO TROCAR O CURSO
        turnos = new String[]{};
    }

    // =====================================================
    // FILTRAR TURNOS PELO CURSO E ANO
    // =====================================================
    private void filtrarTurnosPorCursoEAno(
            String cursoSelecionado,
            String anoSelecionado
    ) {

        LinkedHashSet<String> listaTurnos =
                new LinkedHashSet<>();

        String cursoCompletoEsperado =
                cursoSelecionado.trim() + " " +
                        anoSelecionado.trim();

        for (int i = 0;
             i < todosCursosCompletos.size();
             i++) {

            String cursoCompleto =
                    todosCursosCompletos.get(i);

            String turno =
                    todosTurnos.get(i);

            if (cursoCompleto.equalsIgnoreCase(
                    cursoCompletoEsperado
            ) && turno != null &&
                    !turno.trim().isEmpty()) {

                listaTurnos.add(turno.trim());
            }
        }

        ArrayList<String> turnosOrdenados =
                new ArrayList<>(listaTurnos);

        Collections.sort(turnosOrdenados, (a, b) -> {

            int ordemA = ordemTurno(a);

            int ordemB = ordemTurno(b);

            if (ordemA != ordemB) {

                return Integer.compare(
                        ordemA,
                        ordemB
                );
            }

            return a.compareToIgnoreCase(b);
        });

        turnos = turnosOrdenados.toArray(
                new String[0]
        );
    }

    // =====================================================
    // VALIDAR E ABRIR ÁREA DO ALUNO
    // =====================================================
    private void validarEEntrar() {

        String cursoSelecionado =
                txtCurso.getText().toString();

        String anoSelecionado =
                txtAno.getText().toString();

        String turnoSelecionado =
                txtTurno.getText().toString();

        // VALIDAR CURSO
        if (cursoSelecionado.equals(
                "Selecione o Curso"
        )) {

            Toast.makeText(
                    this,
                    "Selecione o curso.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // VALIDAR ANO
        if (anoSelecionado.equals(
                "Selecione o Ano/Módulo"
        )) {

            Toast.makeText(
                    this,
                    "Selecione o ano/módulo.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // VALIDAR TURNO
        if (turnoSelecionado.equals(
                "Selecione o Turno"
        )) {

            Toast.makeText(
                    this,
                    "Selecione o turno.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // VERIFICAR COMBINAÇÃO
        if (!existeCombinacao(
                cursoSelecionado,
                anoSelecionado,
                turnoSelecionado
        )) {

            Toast.makeText(
                    this,
                    "Essa combinação de curso, ano e turno não existe.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        // ABRIR TELA DO ALUNO
        Intent intent = new Intent(
                MainActivity.this,
                AlunoActivity.class
        );

        intent.putExtra(
                "curso",
                cursoSelecionado
        );

        intent.putExtra(
                "ano",
                anoSelecionado
        );

        intent.putExtra(
                "turno",
                turnoSelecionado
        );

        startActivity(intent);
    }

    // =====================================================
    // VERIFICAR SE A COMBINAÇÃO EXISTE
    // =====================================================
    private boolean existeCombinacao(
            String cursoSelecionado,
            String anoSelecionado,
            String turnoSelecionado
    ) {

        String cursoCompletoEsperado =
                cursoSelecionado.trim() + " " +
                        anoSelecionado.trim();

        for (int i = 0;
             i < todosCursosCompletos.size();
             i++) {

            String cursoCompleto =
                    todosCursosCompletos.get(i);

            String turno =
                    todosTurnos.get(i);

            if (cursoCompleto.equalsIgnoreCase(
                    cursoCompletoEsperado
            ) && turno != null &&
                    turno.equalsIgnoreCase(
                            turnoSelecionado.trim()
                    )) {

                return true;
            }
        }

        return false;
    }

    // =====================================================
    // EXTRAIR ANO DO CURSO
    // =====================================================
    private String extrairAno(String cursoCompleto) {

        String[] partes =
                cursoCompleto.trim().split(" ");

        if (partes.length > 0) {

            String ultimaParte =
                    partes[partes.length - 1];

            if (ultimaParte.matches("\\d{4}")) {

                return ultimaParte;
            }
        }

        return "";
    }

    // =====================================================
    // REMOVER ANO DO NOME DO CURSO
    // =====================================================
    private String removerAno(String cursoCompleto) {

        return cursoCompleto.trim()
                .replaceAll("\\s\\d{4}$", "")
                .trim();
    }

    // =====================================================
    // ORDENAR TURNOS
    // =====================================================
    private int ordemTurno(String turno) {

        String t = turno.toLowerCase().trim();

        if (t.contains("manhã") ||
                t.contains("manha")) {

            return 1;
        }

        if (t.contains("tarde")) {

            return 2;
        }

        if (t.contains("noite")) {

            return 3;
        }

        return 4;
    }
}
