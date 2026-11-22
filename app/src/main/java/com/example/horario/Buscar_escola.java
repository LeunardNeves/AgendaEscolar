package com.example.horario;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import java.util.Locale;

public class Buscar_escola extends AppCompatActivity {

    private EditText edtCodigoEscola;
    private AppCompatButton btnBuscarEscola;
    private LinearLayout btnLerQrCode;
    private ImageView btnVoltarBuscar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_buscar_escola);

        // CONECTAR OS COMPONENTES DO XML
        edtCodigoEscola = findViewById(R.id.edtCodigoEscola);

        btnBuscarEscola = findViewById(R.id.btnBuscarEscola);

        btnLerQrCode = findViewById(R.id.btnLerQrCode);

        btnVoltarBuscar = findViewById(R.id.btnVoltarBuscar);

        // BOTÃO VOLTAR
        btnVoltarBuscar.setOnClickListener(v -> finish());

        // BOTÃO BUSCAR ESCOLA
        btnBuscarEscola.setOnClickListener(v -> {

            String codigo = edtCodigoEscola
                    .getText()
                    .toString()
                    .trim()
                    .toUpperCase(Locale.ROOT);

            if (codigo.isEmpty()) {

                edtCodigoEscola.setError(
                        "Digite o código da escola."
                );

                edtCodigoEscola.requestFocus();

                return;
            }

            Toast.makeText(
                    Buscar_escola.this,
                    "Código informado: " + codigo,
                    Toast.LENGTH_SHORT
            ).show();

            // NAVEGAÇÃO TEMPORÁRIA PARA TESTAR AS TELAS
            Intent intent = new Intent(
                    Buscar_escola.this,
                    MainActivity.class
            );

            startActivity(intent);

            // FUTURAMENTE:
            // Consultar o código da escola no Firebase
            // antes de permitir o acesso.
        });

        // BOTÃO LER QR CODE
        btnLerQrCode.setOnClickListener(v -> {

            Toast.makeText(
                    Buscar_escola.this,
                    "Leitor de QR Code será implementado.",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }
}