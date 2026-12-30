
package com.example.marca_tento;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.marca_tento.conexao.FirebaseManager;
import com.example.marca_tento.conexao.JogadorRepository;
import com.example.marca_tento.model.Jogador;

import java.util.ArrayList;
import java.util.List;

public class ActivityJogadores extends AppCompatActivity {

    private RecyclerView recyclerJogadores;
    private LinearLayout layoutSemJogadores;
    private Button btnCadastrarJogador;

    private JogadorAdapter adapter;
    private final List<Jogador> jogadores = new ArrayList<>();

    private JogadorRepository jogadorRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_jogadores);

        inicializarComponentes();

        jogadorRepository = new JogadorRepository();

        configurarRecyclerView();
        configurarBotoes();

        autenticarECarregarJogadores();
    }

    private void inicializarComponentes() {

        recyclerJogadores = findViewById(R.id.recyclerJogadores);

        layoutSemJogadores = findViewById(R.id.layoutSemJogadores);

        btnCadastrarJogador = findViewById(R.id.btnCadastrarJogador);
    }

    private void configurarRecyclerView() {

        recyclerJogadores.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new JogadorAdapter(jogadores, jogador -> {

            abrirEdicaoJogador(jogador);

        });

        recyclerJogadores.setAdapter(adapter);
    }

    private void configurarBotoes() {

        btnCadastrarJogador.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ActivityJogadores.this,
                    ActivityCadastrarJogador.class
            );

            startActivity(intent);
        });
    }

    private void abrirEdicaoJogador(Jogador jogador) {

        Intent intent = new Intent(
                ActivityJogadores.this,
                ActivityEditarJogador.class
        );

        intent.putExtra("jogadorId", jogador.getJogadorId());
        intent.putExtra("nome", jogador.getNome());
        intent.putExtra("apelido", jogador.getApelido());

        startActivity(intent);
    }

    private void autenticarECarregarJogadores() {

        FirebaseManager.autenticar(
                new FirebaseManager.AuthCallback() {

                    @Override
                    public void onSuccess(String uid) {
                        carregarJogadores();
                    }

                    @Override
                    public void onError(Exception erro) {

                        Toast.makeText(
                                ActivityJogadores.this,
                                erro != null && erro.getMessage() != null
                                        ? erro.getMessage()
                                        : "Erro na autenticação",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void carregarJogadores() {

        jogadorRepository.listarJogadores(
                new JogadorRepository.ListaCallback() {

                    @Override
                    public void sucesso(List<Jogador> lista) {

                        jogadores.clear();
                        jogadores.addAll(lista);

                        adapter.notifyDataSetChanged();

                        atualizarListaVazia();
                    }

                    @Override
                    public void erro(String mensagem) {

                        Toast.makeText(
                                ActivityJogadores.this,
                                mensagem,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void atualizarListaVazia() {

        boolean listaVazia = jogadores.isEmpty();

        layoutSemJogadores.setVisibility(
                listaVazia ? View.VISIBLE : View.GONE
        );

        recyclerJogadores.setVisibility(
                listaVazia ? View.GONE : View.VISIBLE
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (jogadorRepository != null && adapter != null) {
            autenticarECarregarJogadores();
        }
    }
}
