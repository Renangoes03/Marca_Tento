
package com.example.marca_tento;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.marca_tento.control.Baralho;
import com.example.marca_tento.model.Carta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ActivityBaterReis extends AppCompatActivity {

    private TextView txtStatus;
    private TextView txtJogador;
    private TextView txtCarta;
    private TextView txtTime1;
    private TextView txtTime2;

    private Button btnDistribuir;

    private List<String> todosJogadores;

    private int tamanhoEquipe = 2;

    private final List<String> time1 = new ArrayList<>();
    private final List<String> time2 = new ArrayList<>();
    private final List<String> jogadoresPendentes = new ArrayList<>();

    private Baralho baralho;

    private boolean distribuindo = false;
    private boolean finalizado = false;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private final Runnable distribuirRunnable = new Runnable() {
        @Override
        public void run() {
            distribuirProximaCarta();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_bater_reis);

        inicializarComponentes();
        iniciarJogo();
    }

    private void inicializarComponentes() {

        txtStatus = findViewById(R.id.txtStatus);
        txtJogador = findViewById(R.id.txtJogador);
        txtCarta = findViewById(R.id.txtCarta);
        txtTime1 = findViewById(R.id.txtTime1);
        txtTime2 = findViewById(R.id.txtTime2);

        btnDistribuir = findViewById(R.id.btnDistribuir);

        btnDistribuir.setOnClickListener(v -> {

            if (!distribuindo && !sorteioConcluido()) {

                distribuindo = true;

                btnDistribuir.setEnabled(false);

                txtStatus.setText("Distribuindo cartas...");

                handler.post(distribuirRunnable);
            }
        });
    }

    private void iniciarJogo() {

        ArrayList<String> nomesParam =
                getIntent().getStringArrayListExtra("nomesJogadores");

        if (nomesParam == null || nomesParam.isEmpty()) {
            nomesParam =
                    getIntent().getStringArrayListExtra("jogadores");
        }

        tamanhoEquipe =
                getIntent().getIntExtra("tamanhoEquipe", 2);

        ArrayList<String> listaNomes;

        if (nomesParam == null || nomesParam.isEmpty()) {

            // Jogadores padrão caso a Activity seja aberta diretamente

            listaNomes = new ArrayList<>();

            listaNomes.add("Jogador 1");
            listaNomes.add("Jogador 2");
            listaNomes.add("Jogador 3");
            listaNomes.add("Jogador 4");

            if (tamanhoEquipe > 2) {
                listaNomes.add("Jogador 5");
                listaNomes.add("Jogador 6");
            }

        } else {

            listaNomes = new ArrayList<>(nomesParam);
        }

        todosJogadores = new ArrayList<>(listaNomes);

        jogadoresPendentes.clear();
        jogadoresPendentes.addAll(todosJogadores);

        Collections.shuffle(jogadoresPendentes);

        time1.clear();
        time2.clear();

        baralho = new Baralho();
        baralho.embaralhar();

        atualizarTimes();

        txtStatus.setText("Toque em COMEÇAR para sortear os Reis");

        txtJogador.setText("Aguardando início");

        txtCarta.setText("👑");

        btnDistribuir.setText("COMEÇAR");
        btnDistribuir.setEnabled(true);
    }

    private boolean sorteioConcluido() {

        return time1.size() >= tamanhoEquipe
                && time2.size() >= tamanhoEquipe;
    }

    private void distribuirProximaCarta() {

        if (finalizado) {
            return;
        }

        if (sorteioConcluido()) {
            finalizarJogo();
            return;
        }

        // Se a fila acabar, somente jogadores sem time retornam

        if (jogadoresPendentes.isEmpty()) {

            for (String jogador : todosJogadores) {

                if (!time1.contains(jogador)
                        && !time2.contains(jogador)
                        && !jogadoresPendentes.contains(jogador)) {

                    jogadoresPendentes.add(jogador);
                }
            }

            Collections.shuffle(jogadoresPendentes);
        }

        if (jogadoresPendentes.isEmpty()) {
            txtStatus.setText("Não há jogadores disponíveis.");
            return;
        }

        if (baralho.acabou()) {

            baralho = new Baralho();
            baralho.embaralhar();
        }

        String jogadorAtual = jogadoresPendentes.remove(0);

        Carta carta = baralho.retirarCarta();

        if (carta == null) {

            baralho = new Baralho();
            baralho.embaralhar();

            handler.post(distribuirRunnable);
            return;
        }

        txtJogador.setText("Jogador: " + jogadorAtual);

        txtCarta.setText(
                carta.getValor() + "\n"
                        + simboloNaipe(carta.getNaipe())
        );

        // Animação da carta

        txtCarta.setAlpha(0f);
        txtCarta.setScaleX(0.5f);
        txtCarta.setScaleY(0.5f);

        txtCarta.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(300)
                .start();

        boolean tirouRei = carta.ehRei();

        if (tirouRei) {

            if (time1.size() < tamanhoEquipe) {

                time1.add(jogadorAtual);

                txtStatus.setText(
                        jogadorAtual + " TIROU REI! (Time 1)"
                );

            } else if (time2.size() < tamanhoEquipe) {

                time2.add(jogadorAtual);

                txtStatus.setText(
                        jogadorAtual + " TIROU REI! (Time 2)"
                );
            }

            txtStatus.setTextColor(
                    android.graphics.Color.YELLOW
            );

        } else {

            // Quem não tirou Rei continua participando

            jogadoresPendentes.add(jogadorAtual);

            txtStatus.setText(
                    jogadorAtual + " tirou "
                            + carta.getValor()
                            + ". Próximo!"
            );

            txtStatus.setTextColor(
                    android.graphics.Color.WHITE
            );
        }

        atualizarTimes();

        if (sorteioConcluido()) {

            handler.postDelayed(
                    this::finalizarJogo,
                    1200
            );

        } else {

            long delay = tirouRei ? 1400 : 800;

            handler.postDelayed(
                    distribuirRunnable,
                    delay
            );
        }
    }

    private String simboloNaipe(String naipe) {

        if (naipe == null) {
            return "";
        }

        switch (naipe) {

            case "Copas":
                return "♥";

            case "Ouros":
                return "♦";

            case "Paus":
                return "♣";

            case "Espadas":
                return "♠";

            default:
                return naipe;
        }
    }

    private void atualizarTimes() {

        txtTime1.setText(
                "TIME 1 👑\n" + jogadoresFormatados(time1)
        );

        txtTime2.setText(
                "TIME 2 👑\n" + jogadoresFormatados(time2)
        );
    }

    private String jogadoresFormatados(List<String> lista) {

        if (lista.isEmpty()) {
            return "Aguardando...";
        }

        StringBuilder sb = new StringBuilder();

        for (String jogador : lista) {

            sb.append("• ")
                    .append(jogador)
                    .append("\n");
        }

        return sb.toString().trim();
    }

    private void finalizarJogo() {

        if (finalizado || !sorteioConcluido()) {
            return;
        }

        finalizado = true;
        distribuindo = false;

        handler.removeCallbacksAndMessages(null);

        atualizarTimes();

        txtStatus.setText("TIMES FORMADOS!");

        txtStatus.setTextColor(
                android.graphics.Color.GREEN
        );

        txtJogador.setText("Sorteio concluído!");

        txtCarta.setText("👑");

        btnDistribuir.setText("SORTEIO CONCLUÍDO");

        btnDistribuir.setEnabled(false);

        // Abrir ActivityPlacar

        Intent intent = new Intent(
                ActivityBaterReis.this,
                ActivityPlacar.class
        );

        // Enviar jogadores do Time 1

        intent.putStringArrayListExtra(
                "time1",
                new ArrayList<>(time1)
        );

        // Enviar jogadores do Time 2

        intent.putStringArrayListExtra(
                "time2",
                new ArrayList<>(time2)
        );

        // Enviar tamanho das equipes

        intent.putExtra(
                "tamanhoEquipe",
                tamanhoEquipe
        );

        startActivity(intent);

        finish();
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        super.onDestroy();
    }
}
