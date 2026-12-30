
package com.example.marca_tento;

import android.content.Intent;
import android.graphics.Color;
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

    private ArrayList<String> todosJogadores;

    private int tamanhoEquipe = 2;

    // Participantes com nome e ID associados.
    private static class Participante {

        String nome;
        String jogadorId;

        Participante(String nome, String jogadorId) {
            this.nome = nome;
            this.jogadorId = jogadorId;
        }
    }

    private final List<Participante> time1 = new ArrayList<>();
    private final List<Participante> time2 = new ArrayList<>();

    private final List<Participante> jogadoresPendentes =
            new ArrayList<>();

    private final List<Participante> reservas =
            new ArrayList<>();

    private Baralho baralho;

    private boolean distribuindo = false;
    private boolean finalizado = false;

    // Configurações recebidas de Nova Partida.
    private boolean novaPartida = false;
    private boolean manterPlacar = false;

    // Pontuação que será preservada.
    private int pontosTime1 = 0;
    private int pontosTime2 = 0;

    // Identificação da partida anterior no Firestore.
    private String partidaAnteriorId = null;

    // Define qual time receberá o próximo Rei.
    // 1 = Time 1
    // 2 = Time 2
    private int proximoTime = 1;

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

        btnDistribuir.setEnabled(false);
        btnDistribuir.setText("DISTRIBUINDO...");
    }

    private void iniciarJogo() {

        // Recebe as configurações de Nova Partida.
        novaPartida = getIntent().getBooleanExtra(
                "novaPartida", false
        );

        manterPlacar = getIntent().getBooleanExtra(
                "manterPlacar", false
        );

        // Recebe a pontuação anterior.
        pontosTime1 = getIntent().getIntExtra(
                "pontosTime1", 0
        );

        pontosTime2 = getIntent().getIntExtra(
                "pontosTime2", 0
        );

        // Recebe o ID da partida anterior.
        partidaAnteriorId = getIntent().getStringExtra(
                "partidaAnteriorId"
        );

        // Bater Reis iniciado pela tela inicial
        // sempre começa uma partida completamente nova.
        if (!novaPartida) {

            manterPlacar = false;
            pontosTime1 = 0;
            pontosTime2 = 0;
            partidaAnteriorId = null;
        }

        ArrayList<String> nomesParam =
                getIntent().getStringArrayListExtra(
                        "nomesJogadores"
                );

        if (nomesParam == null || nomesParam.isEmpty()) {

            nomesParam =
                    getIntent().getStringArrayListExtra(
                            "jogadores"
                    );
        }

        // Recebe os IDs enviados pela ActivityCadastroJogadores.
        ArrayList<String> idsParam =
                getIntent().getStringArrayListExtra(
                        "idsJogadores"
                );

        tamanhoEquipe = getIntent().getIntExtra(
                "tamanhoEquipe", 2
        );

        if (tamanhoEquipe != 2 && tamanhoEquipe != 3) {
            tamanhoEquipe = 2;
        }

        // Jogadores padrão caso a Activity seja aberta diretamente.
        if (nomesParam == null || nomesParam.isEmpty()) {

            nomesParam = new ArrayList<>();

            nomesParam.add("Jogador 1");
            nomesParam.add("Jogador 2");
            nomesParam.add("Jogador 3");
            nomesParam.add("Jogador 4");

            if (tamanhoEquipe == 3) {

                nomesParam.add("Jogador 5");
                nomesParam.add("Jogador 6");
            }

            // Jogadores padrão não possuem ID cadastrado.
            idsParam = new ArrayList<>();
        }

        // Garante que a lista de IDs tenha o mesmo tamanho
        // da lista de nomes.
        if (idsParam == null) {
            idsParam = new ArrayList<>();
        }

        while (idsParam.size() < nomesParam.size()) {
            idsParam.add("");
        }

        // Remove possíveis IDs excedentes.
        while (idsParam.size() > nomesParam.size()) {
            idsParam.remove(idsParam.size() - 1);
        }

        todosJogadores = new ArrayList<>(nomesParam);

        // Limpa os dados anteriores.
        time1.clear();
        time2.clear();
        jogadoresPendentes.clear();
        reservas.clear();

        // Cria os participantes mantendo nome e ID juntos.
        for (int i = 0; i < nomesParam.size(); i++) {

            String nome = nomesParam.get(i);
            String jogadorId = idsParam.get(i);

            if (nome == null) {
                nome = "";
            }

            if (jogadorId == null) {
                jogadorId = "";
            }

            Participante participante =
                    new Participante(nome, jogadorId);

            jogadoresPendentes.add(participante);
        }

        // Embaralha os participantes sem separar os IDs.
        Collections.shuffle(jogadoresPendentes);

        proximoTime = 1;

        finalizado = false;
        distribuindo = true;

        baralho = new Baralho();
        baralho.embaralhar();

        atualizarTimes();

        txtStatus.setText("BATER REIS INICIANDO...");
        txtStatus.setTextColor(Color.WHITE);

        txtJogador.setText("Preparando o sorteio...");

        txtCarta.setText("👑");

        btnDistribuir.setText("DISTRIBUINDO...");
        btnDistribuir.setEnabled(false);

        // Verifica se existem jogadores suficientes.
        if (todosJogadores.size() < tamanhoEquipe * 2) {

            txtStatus.setText(
                    "Jogadores insuficientes para formar os times."
            );

            txtJogador.setText("Adicione mais participantes.");

            distribuindo = false;

            btnDistribuir.setText("JOGADORES INSUFICIENTES");

            return;
        }

        // Inicia automaticamente o Bater Reis.
        handler.postDelayed(distribuirRunnable, 1000);
    }

    private boolean sorteioConcluido() {

        return time1.size() >= tamanhoEquipe
                && time2.size() >= tamanhoEquipe;
    }

    private void distribuirProximaCarta() {

        if (finalizado || !distribuindo) {
            return;
        }

        // Se os dois times estiverem completos.
        if (sorteioConcluido()) {
            finalizarJogo();
            return;
        }

        // Se não houver mais jogadores na fila.
        if (jogadoresPendentes.isEmpty()) {
            finalizarJogo();
            return;
        }

        // Se o baralho terminar, embaralha novamente.
        if (baralho.acabou()) {

            baralho = new Baralho();
            baralho.embaralhar();
        }

        // Retira o próximo participante.
        Participante jogadorAtual =
                jogadoresPendentes.remove(0);

        Carta carta = baralho.retirarCarta();

        if (carta == null) {

            jogadoresPendentes.add(0, jogadorAtual);

            baralho = new Baralho();
            baralho.embaralhar();

            handler.postDelayed(distribuirRunnable, 300);

            return;
        }

        // Mostra o jogador atual.
        txtJogador.setText(
                "Jogador: " + jogadorAtual.nome
        );

        // Mostra a carta.
        txtCarta.setText(
                carta.getValor() + "\n"
                        + simboloNaipe(carta.getNaipe())
        );

        // Animação da carta.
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

            adicionarAoTime(jogadorAtual);

            txtStatus.setText(
                    jogadorAtual.nome + " TIROU REI! 👑"
            );

            txtStatus.setTextColor(Color.YELLOW);

        } else {

            // Quem não tirou Rei continua participando.
            jogadoresPendentes.add(jogadorAtual);

            txtStatus.setText(
                    jogadorAtual.nome + " tirou "
                            + carta.getValor()
                            + ". Próximo!"
            );

            txtStatus.setTextColor(Color.WHITE);
        }

        atualizarTimes();

        // Verifica se já podemos completar um time automaticamente.
        completarTimeAutomaticamente();

        atualizarTimes();

        // Verifica se o sorteio terminou.
        if (sorteioConcluido()) {

            handler.postDelayed(
                    this::finalizarJogo,
                    1200
            );

            return;
        }

        // Continua distribuindo.
        long delay = tirouRei ? 1400 : 800;

        handler.postDelayed(
                distribuirRunnable,
                delay
        );
    }

    // Alterna entre Time 1 e Time 2.
    private void adicionarAoTime(Participante jogador) {

        // Verifica se o próximo time já está completo.
        if (proximoTime == 1 && time1.size() >= tamanhoEquipe) {
            proximoTime = 2;
        }

        if (proximoTime == 2 && time2.size() >= tamanhoEquipe) {
            proximoTime = 1;
        }

        // Adiciona no Time 1.
        if (proximoTime == 1) {

            if (time1.size() < tamanhoEquipe) {

                time1.add(jogador);

                // Próximo Rei vai para o Time 2.
                proximoTime = 2;

                return;
            }
        }

        // Adiciona no Time 2.
        if (proximoTime == 2) {

            if (time2.size() < tamanhoEquipe) {

                time2.add(jogador);

                // Próximo Rei vai para o Time 1.
                proximoTime = 1;

                return;
            }
        }

        // Caso um dos times esteja cheio,
        // o jogador entra no time que ainda tem vaga.
        if (time1.size() < tamanhoEquipe) {

            time1.add(jogador);
            proximoTime = 2;

        } else if (time2.size() < tamanhoEquipe) {

            time2.add(jogador);
            proximoTime = 1;
        }
    }

    // Completa automaticamente o time que estiver faltando jogadores.
    private void completarTimeAutomaticamente() {

        if (jogadoresPendentes.isEmpty()) {
            return;
        }

        // Time 1 completo: verifica se os restantes
        // são exatamente a quantidade necessária para o Time 2.
        if (time1.size() == tamanhoEquipe
                && time2.size() < tamanhoEquipe) {

            int vagasRestantes =
                    tamanhoEquipe - time2.size();

            if (jogadoresPendentes.size() == vagasRestantes) {

                time2.addAll(jogadoresPendentes);

                jogadoresPendentes.clear();

                txtStatus.setText(
                        "TIME 2 COMPLETADO AUTOMATICAMENTE!"
                );

                txtStatus.setTextColor(Color.GREEN);
            }
        }

        // Time 2 completo: verifica se os restantes
        // são exatamente a quantidade necessária para o Time 1.
        else if (time2.size() == tamanhoEquipe
                && time1.size() < tamanhoEquipe) {

            int vagasRestantes =
                    tamanhoEquipe - time1.size();

            if (jogadoresPendentes.size() == vagasRestantes) {

                time1.addAll(jogadoresPendentes);

                jogadoresPendentes.clear();

                txtStatus.setText(
                        "TIME 1 COMPLETADO AUTOMATICAMENTE!"
                );

                txtStatus.setTextColor(Color.GREEN);
            }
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

    // Atualiza os nomes dos times na tela.
    private void atualizarTimes() {

        txtTime1.setText(
                "TIME 1 👑\n" + jogadoresFormatados(time1)
        );

        txtTime2.setText(
                "TIME 2 👑\n" + jogadoresFormatados(time2)
        );
    }

    private String jogadoresFormatados(
            List<Participante> lista) {

        if (lista.isEmpty()) {
            return "Aguardando...";
        }

        StringBuilder sb = new StringBuilder();

        for (Participante jogador : lista) {

            sb.append("• ")
                    .append(jogador.nome)
                    .append("\n");
        }

        return sb.toString().trim();
    }

    // Extrai somente os nomes de uma lista de participantes.
    private ArrayList<String> extrairNomes(
            List<Participante> participantes) {

        ArrayList<String> nomes = new ArrayList<>();

        for (Participante participante : participantes) {
            nomes.add(participante.nome);
        }

        return nomes;
    }

    // Extrai os IDs mantendo a mesma ordem dos nomes.
    private ArrayList<String> extrairIds(
            List<Participante> participantes) {

        ArrayList<String> ids = new ArrayList<>();

        for (Participante participante : participantes) {
            ids.add(participante.jogadorId);
        }

        return ids;
    }

    // Finaliza o sorteio e separa os reservas.
    private void finalizarJogo() {

        if (finalizado || !sorteioConcluido()) {
            return;
        }

        finalizado = true;
        distribuindo = false;

        handler.removeCallbacks(distribuirRunnable);

        // Os jogadores que não entraram nos times
        // são identificados como reservas.
        reservas.clear();
        reservas.addAll(jogadoresPendentes);

        jogadoresPendentes.clear();

        atualizarTimes();

        txtStatus.setTextColor(Color.GREEN);

        if (reservas.isEmpty()) {

            txtStatus.setText("TIMES FORMADOS! 👑");

        } else {

            txtStatus.setText(
                    "TIMES FORMADOS!\n"
                            + reservas.size()
                            + " JOGADOR(ES) RESERVA"
            );
        }

        txtJogador.setText("Sorteio concluído!");

        txtCarta.setText("👑");

        btnDistribuir.setText("SORTEIO CONCLUÍDO");
        btnDistribuir.setEnabled(false);

        // Abre a ActivityPlacar após mostrar o resultado.
        handler.postDelayed(() -> abrirPlacar(), 2000);
    }

    // Envia os times, IDs, reservas e configurações para o placar.
    private void abrirPlacar() {

        if (isFinishing() || isDestroyed()) {
            return;
        }

        Intent intent = new Intent(
                ActivityBaterReis.this,
                ActivityPlacar.class
        );

        // Time 1: nomes e IDs correspondentes.
        intent.putStringArrayListExtra(
                "time1",
                extrairNomes(time1)
        );

        intent.putStringArrayListExtra(
                "time1Ids",
                extrairIds(time1)
        );

        // Time 2: nomes e IDs correspondentes.
        intent.putStringArrayListExtra(
                "time2",
                extrairNomes(time2)
        );

        intent.putStringArrayListExtra(
                "time2Ids",
                extrairIds(time2)
        );

        // Jogadores reservas: nomes e IDs correspondentes.
        intent.putStringArrayListExtra(
                "reservas",
                extrairNomes(reservas)
        );

        intent.putStringArrayListExtra(
                "reservasIds",
                extrairIds(reservas)
        );

        // Quantidade de integrantes por equipe.
        intent.putExtra(
                "tamanhoEquipe",
                tamanhoEquipe
        );

        // Quantidade total de jogadores.
        intent.putExtra(
                "totalJogadores",
                todosJogadores.size()
        );

        // Encaminha se é uma Nova Partida.
        intent.putExtra("novaPartida", novaPartida);

        // Encaminha a opção de manter o placar.
        intent.putExtra("manterPlacar", manterPlacar);

        // Se for manter o placar, envia os pontos anteriores.
        // Caso contrário, começa em 0 x 0.
        intent.putExtra(
                "pontosTime1",
                manterPlacar ? pontosTime1 : 0
        );

        intent.putExtra(
                "pontosTime2",
                manterPlacar ? pontosTime2 : 0
        );

        // Esta tela nunca representa a continuação
        // de uma partida pausada.
        intent.putExtra("continuarPartida", false);

        // Só encaminha a partida anterior quando for
        // uma Nova Partida iniciada pelo menu Continuar.
        if (novaPartida && partidaAnteriorId != null) {

            intent.putExtra(
                    "partidaAnteriorId",
                    partidaAnteriorId
            );
        }

        startActivity(intent);

        finish();
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        if (txtCarta != null) {
            txtCarta.animate().cancel();
        }

        super.onDestroy();
    }
}
