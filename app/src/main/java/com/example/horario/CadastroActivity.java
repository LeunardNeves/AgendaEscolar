package com.example.horario;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class CadastroActivity extends AppCompatActivity {

    private EditText edtNome;
    private EditText edtEmail;
    private EditText edtSenha;
    private EditText edtConfirmarSenha;

    private AppCompatButton btnCadastrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_cadastro);

        edtNome = findViewById(R.id.edtNome);
        edtEmail = findViewById(R.id.edtEmail);
        edtSenha = findViewById(R.id.edtSenha);
        edtConfirmarSenha =
                findViewById(R.id.edtConfirmarSenha);

        btnCadastrar = findViewById(R.id.btnCadastrar);

        ImageView btnVoltar =
                findViewById(R.id.btnVoltarCadastro);

        TextView txtEntrar =
                findViewById(R.id.txtEntrar);

        // VOLTAR PARA TELA ANTERIOR
        btnVoltar.setOnClickListener(v -> finish());

        // CADASTRAR
        btnCadastrar.setOnClickListener(v -> validarCadastro());

        // JÁ POSSUI CONTA? ENTRAR
        txtEntrar.setOnClickListener(v -> {

            Intent intent = new Intent(
                    CadastroActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);
        });
    }

    private void validarCadastro() {

        String nome = edtNome.getText() == null
                ? ""
                : edtNome.getText().toString().trim();

        String email = edtEmail.getText() == null
                ? ""
                : edtEmail.getText().toString().trim();

        String senha = edtSenha.getText() == null
                ? ""
                : edtSenha.getText().toString();

        String confirmar = edtConfirmarSenha.getText() == null
                ? ""
                : edtConfirmarSenha.getText().toString();

        if (nome.isEmpty()) {
            edtNome.setError("Informe seu nome.");
            edtNome.requestFocus();
            return;
        }

        if (email.isEmpty() ||
                !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            edtEmail.setError("Informe um e-mail válido.");
            edtEmail.requestFocus();
            return;
        }

        if (senha.length() < 6) {
            edtSenha.setError(
                    "A senha deve ter pelo menos 6 caracteres."
            );
            edtSenha.requestFocus();
            return;
        }

        if (!senha.equals(confirmar)) {
            edtConfirmarSenha.setError(
                    "As senhas não coincidem."
            );
            edtConfirmarSenha.requestFocus();
            return;
        }

        Toast.makeText(
                this,
                "Dados validados! Próximo passo: salvar no Firebase.",
                Toast.LENGTH_LONG
        ).show();
    }
}