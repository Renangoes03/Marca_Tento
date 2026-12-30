
package com.example.marca_tento;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.marca_tento.conexao.FirebaseManager;
import com.example.marca_tento.conexao.JogadorRepository;
import com.example.marca_tento.model.Jogador;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class ActivityCadastroJogadores extends AppCompatActivity {

    private Spinner spinnerEquipe;
    private Spinner spinnerQuantidade;
    private LinearLayout containerJogadores;
    private Button btnContinuar;
    private TextView txtQuantidade;

    private final ArrayList<AutoCompleteTextView> camposJogadores =
            new ArrayList<>();

    private final ArrayList<String> nomesJogadoresCadastrados =
            new ArrayList<>();

    // Relaciona o nome do jogador ao seu ID no Firebase.
    private final Map<String, String> jogadorIdPorNome =
            new HashMap<>();

    private JogadorRepository jogadorRepository;

    private int tamanhoEquipe = 2;
    private int quantidadeJogadores = 4;

    // Configurações de Nova Partida.
    private boolean novaPartida = false;
    private boolean manterPlacar = false;

    // Pontuação e identificação da partida anterior.
    private int pontosTime1 = 0;
    private int pontosTime2 = 0;
    private String partidaAnteriorId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_cadastro_jogadores);

        novaPartida = getIntent().getBooleanExtra(
                "novaPartida", false
        );

        manterPlacar = getIntent().getBooleanExtra(
                "manterPlacar", false
        );

        pontosTime1 = getIntent().getIntExtra(
                "pontosTime1", 0
        );

        pontosTime2 = getIntent().getIntExtra(
                "pontosTime2", 0
        );

        partidaAnteriorId = getIntent().getStringExtra(
                "partidaAnteriorId"
        );

        inicializarComponentes();

        configurarEquipe();

        configurarQuantidade();

        btnContinuar.setOnClickListener(v -> continuar());

        carregarJogadoresCadastrados();
    }

    private void inicializarComponentes() {

        spinnerEquipe = findViewById(R.id.spinnerEquipe);

        spinnerQuantidade = findViewById(R.id.spinnerQuantidade);

        containerJogadores = findViewById(R.id.containerJogadores);

        btnContinuar = findViewById(R.id.btnContinuar);

        txtQuantidade = findViewById(R.id.txtQuantidade);

        jogadorRepository = new JogadorRepository();
    }

    private void configurarEquipe() {

        String[] equipes = {"Dupla", "Trio"};

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        equipes
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerEquipe.setAdapter(adapter);

        spinnerEquipe.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        tamanhoEquipe = position == 0 ? 2 : 3;

                        configurarQuantidade();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                }
        );
    }

    private void configurarQuantidade() {

        String[] quantidades;

        if (tamanhoEquipe == 2) {

            quantidades = new String[]{
                    "4", "5", "6", "7", "8", "10"
            };

        } else {

            quantidades = new String[]{
                    "6", "7", "8", "9", "10"
            };
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        quantidades
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerQuantidade.setAdapter(adapter);

        quantidadeJogadores = Integer.parseInt(quantidades[0]);

        spinnerQuantidade.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        quantidadeJogadores = Integer.parseInt(
                                quantidades[position]
                        );

                        gerarCamposJogadores();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                }
        );

        gerarCamposJogadores();
    }

    private void gerarCamposJogadores() {

        if (containerJogadores == null) {
            return;
        }

        containerJogadores.removeAllViews();

        camposJogadores.clear();

        txtQuantidade.setText(
                "Digite ou selecione os " +
                        quantidadeJogadores + " participantes"
        );

        for (int i = 0; i < quantidadeJogadores; i++) {

            AutoCompleteTextView campo =
                    new AutoCompleteTextView(this);

            campo.setHint("Nome do jogador " + (i + 1));

            campo.setSingleLine(true);

            campo.setInputType(
                    InputType.TYPE_CLASS_TEXT |
                            InputType.TYPE_TEXT_FLAG_CAP_WORDS
            );

            campo.setTextSize(16);

            campo.setPadding(24, 18, 24, 18);

            campo.setThreshold(1);

            campo.setBackgroundResource(
                    R.drawable.bg_campo_jogador
            );

            configurarSugestoes(campo);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            params.bottomMargin = 16;

            campo.setLayoutParams(params);

            containerJogadores.addView(campo);

            camposJogadores.add(campo);
        }
    }

    private void configurarSugestoes(
            AutoCompleteTextView campo) {

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_dropdown_item_1line,
                        new ArrayList<>(nomesJogadoresCadastrados)
                );

        campo.setAdapter(adapter);

        campo.setThreshold(1);
    }

    private void atualizarSugestoes() {

        for (AutoCompleteTextView campo : camposJogadores) {

            ArrayAdapter<String> adapter =
                    new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_dropdown_item_1line,
                            new ArrayList<>(nomesJogadoresCadastrados)
                    );

            campo.setAdapter(adapter);

            campo.setThreshold(1);
        }
    }

    private void carregarJogadoresCadastrados() {

        FirebaseManager.autenticar(
                new FirebaseManager.AuthCallback() {

                    @Override
                    public void onSuccess(String uid) {

                        jogadorRepository.listarJogadores(
                                new JogadorRepository.ListaCallback() {

                                    @Override
                                    public void sucesso(
                                            java.util.List<Jogador> jogadores) {

                                        nomesJogadoresCadastrados.clear();
                                        jogadorIdPorNome.clear();

                                        Set<String> nomesAdicionados =
                                                new HashSet<>();

                                        for (Jogador jogador : jogadores) {

                                            if (jogador == null) {
                                                continue;
                                            }

                                            // Somente jogadores ativos.
                                            if (!jogador.isAtivo()) {
                                                continue;
                                            }

                                            String nome = jogador.getNome();

                                            if (nome == null ||
                                                    nome.trim().isEmpty()) {
                                                continue;
                                            }

                                            String nomeNormalizado =
                                                    nome.trim().toLowerCase(
                                                            Locale.ROOT
                                                    );

                                            if (nomesAdicionados.add(
                                                    nomeNormalizado)) {

                                                nomesJogadoresCadastrados.add(
                                                        nome.trim()
                                                );

                                                String jogadorId =
                                                        jogador.getJogadorId();

                                                if (jogadorId != null) {
                                                    jogadorIdPorNome.put(
                                                            nomeNormalizado,
                                                            jogadorId
                                                    );
                                                }
                                            }
                                        }

                                        atualizarSugestoes();
                                    }

                                    @Override
                                    public void erro(String mensagem) {

                                        Toast.makeText(
                                                ActivityCadastroJogadores.this,
                                                "Não foi possível carregar os jogadores cadastrados: "
                                                        + mensagem,
                                                Toast.LENGTH_LONG
                                        ).show();
                                    }
                                }
                        );
                    }

                    @Override
                    public void onError(Exception erro) {

                        Toast.makeText(
                                ActivityCadastroJogadores.this,
                                "Erro na autenticação para carregar jogadores.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void continuar() {

        ArrayList<String> nomesJogadores = new ArrayList<>();

        // IDs na mesma posição dos respectivos nomes.
        ArrayList<String> idsJogadores = new ArrayList<>();

        Set<String> nomesVerificados = new HashSet<>();

        for (int i = 0; i < camposJogadores.size(); i++) {

            String nome = camposJogadores.get(i)
                    .getText()
                    .toString()
                    .trim();

            if (nome.isEmpty()) {

                camposJogadores.get(i).setError(
                        "Digite o nome do jogador"
                );

                camposJogadores.get(i).requestFocus();

                return;
            }

            String nomeNormalizado =
                    nome.toLowerCase(Locale.ROOT);

            if (!nomesVerificados.add(nomeNormalizado)) {

                camposJogadores.get(i).setError(
                        "Esse nome já foi utilizado"
                );

                camposJogadores.get(i).requestFocus();

                return;
            }

            nomesJogadores.add(nome);

            // Se o nome corresponde a um jogador cadastrado,
            // recupera o ID. Caso contrário, envia uma string vazia.
            String jogadorId = jogadorIdPorNome.get(nomeNormalizado);

            if (jogadorId == null) {
                jogadorId = "";
            }

            idsJogadores.add(jogadorId);
        }

        Intent intent = new Intent(
                ActivityCadastroJogadores.this,
                ActivityBaterReis.class
        );

        intent.putStringArrayListExtra(
                "nomesJogadores",
                nomesJogadores
        );

        // Envia os IDs na mesma ordem dos nomes.
        intent.putStringArrayListExtra(
                "idsJogadores",
                idsJogadores
        );

        intent.putExtra(
                "tamanhoEquipe",
                tamanhoEquipe
        );

        intent.putExtra(
                "quantidadeJogadores",
                quantidadeJogadores
        );

        // Encaminha as configurações da partida.
        intent.putExtra("novaPartida", novaPartida);

        if (novaPartida) {

            intent.putExtra("manterPlacar", manterPlacar);

            intent.putExtra("pontosTime1", pontosTime1);

            intent.putExtra("pontosTime2", pontosTime2);

            if (partidaAnteriorId != null) {

                intent.putExtra(
                        "partidaAnteriorId",
                        partidaAnteriorId
                );
            }

        } else {

            intent.putExtra("manterPlacar", false);

            intent.putExtra("pontosTime1", 0);

            intent.putExtra("pontosTime2", 0);

            intent.putExtra("continuarPartida", false);
        }

        startActivity(intent);
    }
}
