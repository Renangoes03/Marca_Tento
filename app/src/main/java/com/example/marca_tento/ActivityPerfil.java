
package com.example.marca_tento;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class ActivityPerfil extends AppCompatActivity {

    private TextView txtNomePerfil;
    private TextView txtTipoConta;
    private TextView txtUidPerfil;
    private TextView txtApelidoPerfil;

    private TextView txtTotalPartidasPerfil;
    private TextView txtTotalVitoriasPerfil;
    private TextView txtTotalDerrotasPerfil;

    private ImageView imgFotoPerfil;

    private Button btnEditarApelido;
    private Button btnVincularConta;
    private Button btnMeusJogadores;
    private Button btnConfiguracoes;
    private Button btnSairPerfil;

    private FirebaseFirestore firestore;
    private FirebaseUser usuario;

    private ActivityResultLauncher<String> seletorImagem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        Window window = getWindow();
        WindowCompat.setDecorFitsSystemWindows(window, false);

        setContentView(R.layout.activity_perfil);

        firestore = FirebaseFirestore.getInstance();
        usuario = FirebaseAuth.getInstance().getCurrentUser();

        inicializarComponentes();
        configurarSeletorImagem();
        carregarDadosConta();
        configurarBotoes();

        esconderBarras();
    }

    // =====================================
    // INICIALIZAR COMPONENTES
    // =====================================

    private void inicializarComponentes() {

        txtNomePerfil = findViewById(R.id.txtNomePerfil);
        txtTipoConta = findViewById(R.id.txtTipoConta);
        txtUidPerfil = findViewById(R.id.txtUidPerfil);
        txtApelidoPerfil = findViewById(R.id.txtApelidoPerfil);

        imgFotoPerfil = findViewById(R.id.imgFotoPerfil);

        btnEditarApelido = findViewById(R.id.btnEditarApelido);
        btnVincularConta = findViewById(R.id.btnVincularConta);
        btnMeusJogadores = findViewById(R.id.btnMeusJogadores);
        btnConfiguracoes = findViewById(R.id.btnConfiguracoes);
        btnSairPerfil = findViewById(R.id.btnSairPerfil);

        txtTotalPartidasPerfil =
                findViewById(R.id.txtTotalPartidasPerfil);

        txtTotalVitoriasPerfil =
                findViewById(R.id.txtTotalVitoriasPerfil);

        txtTotalDerrotasPerfil =
                findViewById(R.id.txtTotalDerrotasPerfil);
    }

    // =====================================
    // SELETOR DE FOTO
    // =====================================

    private void configurarSeletorImagem() {

        seletorImagem = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {

                    if (uri != null) {

                        imgFotoPerfil.setImageURI(uri);

                        Toast.makeText(
                                ActivityPerfil.this,
                                "Foto selecionada! O salvamento será implementado na próxima etapa.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );

        imgFotoPerfil.setOnClickListener(v -> {
            seletorImagem.launch("image/*");
        });
    }

    // =====================================
    // CARREGAR DADOS DA CONTA
    // =====================================

    private void carregarDadosConta() {

        if (usuario == null) {

            txtNomePerfil.setText("Usuário não identificado");
            txtTipoConta.setText("Sem autenticação");
            txtUidPerfil.setText("ID indisponível");
            txtApelidoPerfil.setText("Adicionar apelido");

            return;
        }

        String uid = usuario.getUid();

        txtUidPerfil.setText("ID: " + uid);

        if (usuario.isAnonymous()) {

            txtNomePerfil.setText("Jogador Marca Tento");
            txtTipoConta.setText("Conta de convidado");

        } else {

            String nome = usuario.getDisplayName();

            if (nome != null && !nome.trim().isEmpty()) {
                txtNomePerfil.setText(nome);
            } else {
                txtNomePerfil.setText("Jogador Marca Tento");
            }

            txtTipoConta.setText("Conta vinculada");
        }

        carregarPerfilFirestore(uid);

        // Estatísticas serão carregadas posteriormente.
        txtTotalPartidasPerfil.setText("0");
        txtTotalVitoriasPerfil.setText("0");
        txtTotalDerrotasPerfil.setText("0");
    }

    // =====================================
    // CARREGAR PERFIL DO FIRESTORE
    // =====================================

    private void carregarPerfilFirestore(String uid) {

        firestore.collection("usuarios")
                .document(uid)
                .get()
                .addOnSuccessListener(documento -> {

                    if (documento.exists()) {

                        String apelido = documento.getString("apelido");

                        if (apelido != null && !apelido.trim().isEmpty()) {
                            txtApelidoPerfil.setText(apelido);
                        } else {
                            txtApelidoPerfil.setText("Adicionar apelido");
                        }

                    } else {

                        txtApelidoPerfil.setText("Adicionar apelido");
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            ActivityPerfil.this,
                            "Erro ao carregar perfil: " + e.getMessage(),
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }

    // =====================================
    // EDITAR APELIDO
    // =====================================

    private void abrirDialogEditarApelido() {

        if (usuario == null) {
            Toast.makeText(
                    this,
                    "Usuário não identificado.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        EditText campoApelido = new EditText(this);

        campoApelido.setSingleLine(true);
        campoApelido.setHint("Digite seu apelido");

        String apelidoAtual = txtApelidoPerfil.getText().toString();

        if (!apelidoAtual.equals("Adicionar apelido")) {
            campoApelido.setText(apelidoAtual);
            campoApelido.setSelection(apelidoAtual.length());
        }

        new AlertDialog.Builder(this)
                .setTitle("Editar apelido")
                .setMessage("Escolha como deseja ser chamado no Marca Tento.")
                .setView(campoApelido)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Salvar", (dialog, which) -> {

                    String novoApelido =
                            campoApelido.getText().toString().trim();

                    if (novoApelido.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Digite um apelido.",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    if (novoApelido.length() > 20) {

                        Toast.makeText(
                                this,
                                "O apelido deve ter no máximo 20 caracteres.",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    salvarApelido(novoApelido);
                })
                .show();
    }

    // =====================================
    // SALVAR APELIDO NO FIRESTORE
    // =====================================

    private void salvarApelido(String apelido) {


        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();

        if (usuario == null) {
            Toast.makeText(this,
                    "Usuário não autenticado!",
                    Toast.LENGTH_LONG).show();
            return;
        }

        android.util.Log.d("PERFIL_FIREBASE",
                "Autenticado: " + usuario.isAnonymous());

        android.util.Log.d("PERFIL_FIREBASE",
                "UID: " + usuario.getUid());

        if (usuario == null) {
            return;
        }

        String uid = usuario.getUid();

        Map<String, Object> dados = new HashMap<>();

        dados.put("uid", uid);
        dados.put("apelido", apelido);
        dados.put("atualizadoEm",
                com.google.firebase.Timestamp.now());

        firestore.collection("usuarios")
                .document(uid)
                .set(dados, SetOptions.merge())
                .addOnSuccessListener(unused -> {

                    txtApelidoPerfil.setText(apelido);

                    Toast.makeText(
                            ActivityPerfil.this,
                            "Apelido atualizado com sucesso!",
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            ActivityPerfil.this,
                            "Erro ao salvar apelido: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });


        usuario = FirebaseAuth.getInstance().getCurrentUser();

        if (usuario != null) {
            String uidAtual = usuario.getUid();

            android.util.Log.d("PERFIL_FIREBASE", "UID atual: " + uidAtual);
            android.util.Log.d("PERFIL_FIREBASE", "Documento: usuarios/" + uidAtual);
        }

    }

    // =====================================
    // CONFIGURAR BOTÕES
    // =====================================

    private void configurarBotoes() {

        btnEditarApelido.setOnClickListener(v -> {
            abrirDialogEditarApelido();
        });

        btnMeusJogadores.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ActivityPerfil.this,
                    ActivityJogadores.class
            );

            startActivity(intent);
        });

        btnVincularConta.setOnClickListener(v -> {

            Toast.makeText(
                    ActivityPerfil.this,
                    "Vamos implementar a vinculação da conta.",
                    Toast.LENGTH_SHORT
            ).show();
        });

        btnConfiguracoes.setOnClickListener(v -> {

            Toast.makeText(
                    ActivityPerfil.this,
                    "Configurações serão implementadas.",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // O botão Sair será implementado posteriormente.
    }

    // =====================================
    // ESCONDER BARRAS DO SISTEMA
    // =====================================

    private void esconderBarras() {

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(
                        getWindow(),
                        getWindow().getDecorView()
                );

        controller.hide(WindowInsetsCompat.Type.systemBars());

        controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat
                        .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        );
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        if (hasFocus) {
            esconderBarras();
        }
    }
}
