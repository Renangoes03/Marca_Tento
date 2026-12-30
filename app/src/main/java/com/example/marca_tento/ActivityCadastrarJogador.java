package com.example.marca_tento;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.marca_tento.conexao.JogadorRepository;

public class ActivityCadastrarJogador extends AppCompatActivity {

    private EditText edtNomeJogador;
    private EditText edtApelidoJogador;

    private Button btnSalvarJogador;
    private Button btnCancelarCadastroJogador;

    private JogadorRepository jogadorRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastrar_jogador);

        inicializarComponentes();
        configurarBotoes();
    }

    private void inicializarComponentes() {

        edtNomeJogador = findViewById(R.id.edtNomeJogador);
        edtApelidoJogador = findViewById(R.id.edtApelidoJogador);

        btnSalvarJogador = findViewById(R.id.btnSalvarJogador);
        btnCancelarCadastroJogador =
                findViewById(R.id.btnCancelarCadastroJogador);

        jogadorRepository = new JogadorRepository();
    }

    private void configurarBotoes() {

        btnSalvarJogador.setOnClickListener(v -> salvarJogador());

        btnCancelarCadastroJogador.setOnClickListener(v -> finish());
    }

    private void salvarJogador() {

        String nome = edtNomeJogador.getText().toString().trim();
        String apelido = edtApelidoJogador.getText().toString().trim();

        if (nome.isEmpty()) {
            edtNomeJogador.setError("Informe o nome do jogador");
            edtNomeJogador.requestFocus();
            return;
        }

        btnSalvarJogador.setEnabled(false);

        jogadorRepository.cadastrarJogador(
                nome,
                apelido,
                new JogadorRepository.CadastroCallback() {

                    @Override
                    public void sucesso(String jogadorId) {

                        Toast.makeText(
                                ActivityCadastrarJogador.this,
                                "Jogador cadastrado com sucesso!",
                                Toast.LENGTH_LONG
                        ).show();

                        setResult(RESULT_OK);
                        finish();
                    }

                    @Override
                    public void erro(String mensagem) {

                        btnSalvarJogador.setEnabled(true);

                        Toast.makeText(
                                ActivityCadastrarJogador.this,
                                "Erro: " + mensagem,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }
}
