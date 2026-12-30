
package com.example.marca_tento;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.marca_tento.conexao.JogadorRepository;
import com.example.marca_tento.model.Jogador;

public class ActivityEditarJogador extends AppCompatActivity {

    private EditText edtEditarNomeJogador;
    private EditText edtEditarApelidoJogador;

    private Button btnSalvarEdicaoJogador;
    private Button btnCancelarEdicaoJogador;
    private Button btnAlterarStatusJogador;

    private JogadorRepository jogadorRepository;

    private String jogadorId;

    private boolean jogadorAtivo = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_editar_jogador);

        inicializarComponentes();
        receberDadosJogador();
        configurarBotoes();
        carregarStatusJogador();
    }

    private void inicializarComponentes() {

        edtEditarNomeJogador =
                findViewById(R.id.edtEditarNomeJogador);

        edtEditarApelidoJogador =
                findViewById(R.id.edtEditarApelidoJogador);

        btnSalvarEdicaoJogador =
                findViewById(R.id.btnSalvarEdicaoJogador);

        btnCancelarEdicaoJogador =
                findViewById(R.id.btnCancelarEdicaoJogador);

        btnAlterarStatusJogador =
                findViewById(R.id.btnAlterarStatusJogador);

        jogadorRepository = new JogadorRepository();
    }

    private void receberDadosJogador() {

        jogadorId = getIntent().getStringExtra("jogadorId");

        String nome = getIntent().getStringExtra("nome");
        String apelido = getIntent().getStringExtra("apelido");

        if (jogadorId == null || jogadorId.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "ID do jogador não encontrado.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        edtEditarNomeJogador.setText(
                nome != null ? nome : ""
        );

        edtEditarApelidoJogador.setText(
                apelido != null ? apelido : ""
        );
    }

    private void configurarBotoes() {

        btnSalvarEdicaoJogador.setOnClickListener(
                v -> salvarAlteracoes()
        );

        btnCancelarEdicaoJogador.setOnClickListener(
                v -> finish()
        );

        btnAlterarStatusJogador.setOnClickListener(
                v -> confirmarAlteracaoStatus()
        );
    }

    private void carregarStatusJogador() {

        jogadorRepository.buscarJogador(
                jogadorId,
                new JogadorRepository.ConsultaCallback() {

                    @Override
                    public void sucesso(Jogador jogador) {

                        jogadorAtivo = jogador.isAtivo();

                        atualizarBotaoStatus();
                    }

                    @Override
                    public void erro(String mensagem) {

                        Toast.makeText(
                                ActivityEditarJogador.this,
                                "Erro ao consultar status: " + mensagem,
                                Toast.LENGTH_LONG
                        ).show();

                        btnAlterarStatusJogador.setEnabled(false);
                    }
                }
        );
    }

    private void atualizarBotaoStatus() {

        if (jogadorAtivo) {

            btnAlterarStatusJogador.setText(
                    "DESATIVAR JOGADOR"
            );

            btnAlterarStatusJogador.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            0xFFA83232
                    )
            );

        } else {

            btnAlterarStatusJogador.setText(
                    "ATIVAR JOGADOR"
            );

            btnAlterarStatusJogador.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            0xFF238653
                    )
            );
        }

        btnAlterarStatusJogador.setEnabled(true);
    }

    private void confirmarAlteracaoStatus() {

        boolean novoStatus = !jogadorAtivo;

        String titulo = novoStatus
                ? "Ativar jogador?"
                : "Desativar jogador?";

        String mensagem = novoStatus
                ? "Este jogador ficará disponível para novas partidas."
                : "Este jogador não poderá ser selecionado em novas partidas. Seu histórico será preservado.";

        new AlertDialog.Builder(this)
                .setTitle(titulo)
                .setMessage(mensagem)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton(
                        "Confirmar",
                        (dialog, which) -> alterarStatus(novoStatus)
                )
                .show();
    }

    private void alterarStatus(boolean novoStatus) {

        btnAlterarStatusJogador.setEnabled(false);

        jogadorRepository.alterarStatusJogador(
                jogadorId,
                novoStatus,
                new JogadorRepository.CadastroCallback() {

                    @Override
                    public void sucesso(String id) {

                        jogadorAtivo = novoStatus;

                        Toast.makeText(
                                ActivityEditarJogador.this,
                                novoStatus
                                        ? "Jogador ativado com sucesso!"
                                        : "Jogador desativado com sucesso!",
                                Toast.LENGTH_LONG
                        ).show();

                        setResult(RESULT_OK);
                        finish();
                    }

                    @Override
                    public void erro(String mensagem) {

                        btnAlterarStatusJogador.setEnabled(true);

                        Toast.makeText(
                                ActivityEditarJogador.this,
                                "Erro ao alterar status: " + mensagem,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void salvarAlteracoes() {

        String nome = edtEditarNomeJogador
                .getText().toString().trim();

        String apelido = edtEditarApelidoJogador
                .getText().toString().trim();

        if (nome.isEmpty()) {

            edtEditarNomeJogador.setError(
                    "Informe o nome do jogador"
            );

            edtEditarNomeJogador.requestFocus();
            return;
        }

        btnSalvarEdicaoJogador.setEnabled(false);

        jogadorRepository.atualizarJogador(
                jogadorId,
                nome,
                apelido,
                new JogadorRepository.CadastroCallback() {

                    @Override
                    public void sucesso(String id) {

                        Toast.makeText(
                                ActivityEditarJogador.this,
                                "Jogador atualizado com sucesso!",
                                Toast.LENGTH_LONG
                        ).show();

                        setResult(RESULT_OK);
                        finish();
                    }

                    @Override
                    public void erro(String mensagem) {

                        btnSalvarEdicaoJogador.setEnabled(true);

                        Toast.makeText(
                                ActivityEditarJogador.this,
                                "Erro ao atualizar: " + mensagem,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }
}
