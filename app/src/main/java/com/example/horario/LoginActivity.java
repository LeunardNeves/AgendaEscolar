package com.example.horario;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private EditText editUsuario;
    private EditText editSenha;
    private MaterialButton btnEntrar;
    private ImageView btnVoltarLogin;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);

        db = FirebaseFirestore.getInstance();

        editUsuario = findViewById(R.id.editUsuario);
        editSenha = findViewById(R.id.editSenha);
        btnEntrar = findViewById(R.id.btnEntrar);
        btnVoltarLogin = findViewById(R.id.btnVoltarLogin);

        btnVoltarLogin.setOnClickListener(v -> finish());

        btnEntrar.setOnClickListener(v -> validarLogin());
    }

    private void validarLogin() {

        String emailDigitado =
                editUsuario.getText().toString().trim();

        String senhaDigitada =
                editSenha.getText().toString();

        if (emailDigitado.isEmpty()) {
            editUsuario.setError("Digite seu e-mail");
            editUsuario.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS
                .matcher(emailDigitado).matches()) {

            editUsuario.setError("Digite um e-mail válido");
            editUsuario.requestFocus();
            return;
        }

        if (senhaDigitada.isEmpty()) {
            editSenha.setError("Digite sua senha");
            editSenha.requestFocus();
            return;
        }

        btnEntrar.setEnabled(false);
        btnEntrar.setText("Entrando...");

        db.collection("loginSecretaria")
                .document("acesso")
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    restaurarBotao();

                    if (!documentSnapshot.exists()) {

                        mensagem(
                                "Documento de acesso não encontrado."
                        );
                        return;
                    }

                    String emailBanco =
                            documentSnapshot.getString("email");

                    String senhaBanco =
                            documentSnapshot.getString("senha");

                    if (emailBanco == null || senhaBanco == null) {

                        mensagem(
                                "Dados de acesso não configurados."
                        );
                        return;
                    }

                    if (emailDigitado.equalsIgnoreCase(
                            emailBanco.trim()
                    ) && senhaDigitada.equals(senhaBanco)) {

                        mensagem("Login realizado com sucesso!");

                        abrirPainelAdministrador();

                    } else {

                        mensagem("E-mail ou senha incorretos.");
                    }

                })
                .addOnFailureListener(e -> {

                    restaurarBotao();

                    Toast.makeText(
                            this,
                            "Erro ao acessar o Firebase: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                });
    }

    private void abrirPainelAdministrador() {

        Intent intent = new Intent(
                LoginActivity.this,
                SecretariaActivity.class
        );

        startActivity(intent);
        finish();
    }

    private void restaurarBotao() {

        btnEntrar.setEnabled(true);
        btnEntrar.setText("Entrar");
    }

    private void mensagem(String texto) {

        Toast.makeText(
                this,
                texto,
                Toast.LENGTH_SHORT
        ).show();
    }
}