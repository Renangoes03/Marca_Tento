package com.example.marca_tento;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.example.marca_tento.conexao.FirebaseManager;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ActivityContinuar extends AppCompatActivity {

    private Button btnContinuar;
    private Button btnNovaPartida;
    private Button btnHistorico;

    private boolean firebaseAutenticado = false;

    private FirebaseFirestore firestore;

    private static final String COLECAO_PARTIDAS = "partidas";

    private DocumentSnapshot partidaEncontrada;

    private interface PartidaCallback {
        void onResultado(DocumentSnapshot partida);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        setContentView(R.layout.activity_continuar);

        inicializarComponentes();
        configurarBotoes();
        autenticarFirebase();

        esconderBarras();

        Button btnHistorico = findViewById(R.id.btnHistorico);

        btnHistorico.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ActivityContinuar.this,
                    ActivityHistoricoPartidas.class
            );

            startActivity(intent);
        });
    }

    private void inicializarComponentes() {

        btnContinuar = findViewById(R.id.btnContinuar);
        btnNovaPartida = findViewById(R.id.btnNovaPartida);
        btnHistorico = findViewById(R.id.btnHistorico);

        btnContinuar.setEnabled(false);
        btnNovaPartida.setEnabled(false);
        btnHistorico.setEnabled(false);
    }

    private void configurarBotoes() {

        btnContinuar.setOnClickListener(v -> continuarPartida());

        btnNovaPartida.setOnClickListener(v -> mostrarEscolhaDosTimes());

        btnHistorico.setOnClickListener(v -> {

            Toast.makeText(
                    this,
                    "O histórico será implementado na próxima etapa.",
                    Toast.LENGTH_LONG
            ).show();

        });
    }

    // AUTENTICAÇÃO FIREBASE
    private void autenticarFirebase() {

        FirebaseManager.autenticar(
                new FirebaseManager.AuthCallback() {

                    @Override
                    public void onSuccess(String uid) {

                        runOnUiThread(() -> {

                            firebaseAutenticado = true;

                            firestore = FirebaseManager.getFirestore();

                            btnContinuar.setEnabled(true);
                            btnNovaPartida.setEnabled(true);
                            btnHistorico.setEnabled(true);

                        });
                    }

                    @Override
                    public void onError(Exception erro) {

                        runOnUiThread(() -> {

                            Toast.makeText(
                                    ActivityContinuar.this,
                                    "Erro ao conectar ao Firebase: "
                                            + erro.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();

                        });
                    }
                });
    }

    // BUSCAR A ÚLTIMA PARTIDA EM ANDAMENTO
    private void buscarPartidaAtiva(PartidaCallback callback) {

        if (!firebaseAutenticado) {

            Toast.makeText(
                    this,
                    "Aguarde a conexão com o Firebase.",
                    Toast.LENGTH_SHORT
            ).show();

            callback.onResultado(null);
            return;
        }

        String uid = FirebaseManager.getUid();

        if (uid == null) {

            Toast.makeText(
                    this,
                    "Não foi possível identificar o usuário.",
                    Toast.LENGTH_SHORT
            ).show();

            callback.onResultado(null);
            return;
        }

        firestore.collection(COLECAO_PARTIDAS)
                .whereArrayContains("participantesUids", uid)
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    List<DocumentSnapshot> partidasAtivas =
                            new ArrayList<>();

                    for (DocumentSnapshot documento : querySnapshot) {

                        String status = documento.getString("status");

                        if ("EM_ANDAMENTO".equals(status)) {
                            partidasAtivas.add(documento);
                        }
                    }

                    if (partidasAtivas.isEmpty()) {
                        callback.onResultado(null);
                        return;
                    }

                    // Ordena pela última atualização.
                    Collections.sort(
                            partidasAtivas,
                            (p1, p2) -> Long.compare(
                                    obterDataAtualizacao(p2),
                                    obterDataAtualizacao(p1)
                            )
                    );

                    callback.onResultado(partidasAtivas.get(0));

                })
                .addOnFailureListener(erro -> {

                    Toast.makeText(
                            this,
                            "Erro ao buscar partida: " + erro.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                    callback.onResultado(null);
                });
    }

    private long obterDataAtualizacao(DocumentSnapshot documento) {

        Object data = documento.get("atualizadoEm");

        if (data instanceof Timestamp) {
            return ((Timestamp) data).toDate().getTime();
        }

        if (data instanceof Number) {
            return ((Number) data).longValue();
        }

        return 0;
    }

    // BOTÃO CONTINUAR
    private void continuarPartida() {

        Toast.makeText(
                this,
                "Procurando sua última partida...",
                Toast.LENGTH_SHORT
        ).show();

        buscarPartidaAtiva(partida -> {

            if (partida == null) {

                Toast.makeText(
                        this,
                        "Nenhuma partida em andamento encontrada.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            abrirPartidaExistente(partida);
        });
    }

    // ABRIR PARTIDA EXISTENTE
    private void abrirPartidaExistente(DocumentSnapshot partida) {

        ArrayList<String> time1 = obterLista(partida, "time1");
        ArrayList<String> time2 = obterLista(partida, "time2");
        ArrayList<String> reservas = obterLista(partida, "reservas");

        if (time1.isEmpty() || time2.isEmpty()) {

            Toast.makeText(
                    this,
                    "Os dados dos times estão incompletos.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        int pontosTime1 = obterPontuacao(partida, "pontosTime1");
        int pontosTime2 = obterPontuacao(partida, "pontosTime2");

        int tamanhoEquipe = obterPontuacao(partida, "tamanhoEquipe");

        if (tamanhoEquipe <= 0) {
            tamanhoEquipe = 2;
        }

        // Recupera o estado do truco.
        int valorDaMao = obterPontuacao(partida, "valorDaMao");
        int valorSolicitado = obterPontuacao(partida, "valorSolicitado");
        int timeQuePediu = obterPontuacao(partida, "timeQuePediu");
        int pontosPendentes = obterPontuacao(partida, "pontosPendentes");
        int timeNos = obterPontuacao(partida, "timeNos");

        if (valorDaMao <= 0) {
            valorDaMao = 1;
        }

        if (timeNos != 1 && timeNos != 2) {
            timeNos = 1;
        }

        Intent intent = new Intent(
                ActivityContinuar.this,
                ActivityPlacar.class
        );

        intent.putStringArrayListExtra("time1", time1);
        intent.putStringArrayListExtra("time2", time2);
        intent.putStringArrayListExtra("reservas", reservas);

        intent.putExtra("tamanhoEquipe", tamanhoEquipe);

        intent.putExtra("pontosTime1", pontosTime1);
        intent.putExtra("pontosTime2", pontosTime2);

        // Estado do truco.
        intent.putExtra("valorDaMao", valorDaMao);
        intent.putExtra("valorSolicitado", valorSolicitado);
        intent.putExtra("timeQuePediu", timeQuePediu);
        intent.putExtra("pontosPendentes", pontosPendentes);
        intent.putExtra("timeNos", timeNos);

        intent.putExtra("partidaId", partida.getId());

        intent.putExtra("continuarPartida", true);
        intent.putExtra("novaPartida", false);
        intent.putExtra("manterPlacar", true);

        startActivity(intent);
    }

    // PRIMEIRA ESCOLHA: TIMES
    private void mostrarEscolhaDosTimes() {

        String[] opcoes = {
                "Manter o mesmo time",
                "Formar um novo time"
        };

        new AlertDialog.Builder(this)
                .setTitle("Como deseja iniciar?")
                .setItems(opcoes, (dialog, which) -> {

                    buscarPartidaAtiva(partida -> {

                        partidaEncontrada = partida;

                        if (which == 0) {

                            if (partida == null) {

                                Toast.makeText(
                                        this,
                                        "Não existe uma partida anterior para recuperar os times.",
                                        Toast.LENGTH_LONG
                                ).show();

                                return;
                            }

                            mostrarEscolhaDoPlacar(false);

                        } else {

                            mostrarEscolhaDoPlacar(true);
                        }
                    });

                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // SEGUNDA ESCOLHA: PLACAR
    private void mostrarEscolhaDoPlacar(boolean formarNovoTime) {

        String[] opcoes = {
                "Manter o placar",
                "Iniciar do zero (0 x 0)"
        };

        new AlertDialog.Builder(this)
                .setTitle("Como deseja iniciar o placar?")
                .setItems(opcoes, (dialog, which) -> {

                    boolean manterPlacar = (which == 0);

                    int pontosTime1 = 0;
                    int pontosTime2 = 0;

                    if (manterPlacar && partidaEncontrada != null) {

                        pontosTime1 = obterPontuacao(
                                partidaEncontrada,
                                "pontosTime1"
                        );

                        pontosTime2 = obterPontuacao(
                                partidaEncontrada,
                                "pontosTime2"
                        );
                    }

                    if (formarNovoTime) {

                        abrirCadastroNovoTime(
                                manterPlacar,
                                pontosTime1,
                                pontosTime2
                        );

                    } else {

                        abrirPartidaComMesmoTime(
                                manterPlacar,
                                pontosTime1,
                                pontosTime2
                        );
                    }

                })
                .setNegativeButton("Voltar", (dialog, which) ->
                        mostrarEscolhaDosTimes())
                .show();
    }

    // ABRIR PLACAR COM OS MESMOS JOGADORES
    private void abrirPartidaComMesmoTime(
            boolean manterPlacar,
            int pontosTime1,
            int pontosTime2) {

        if (partidaEncontrada == null) {
            return;
        }

        ArrayList<String> time1 =
                obterLista(partidaEncontrada, "time1");

        ArrayList<String> time2 =
                obterLista(partidaEncontrada, "time2");

        ArrayList<String> reservas =
                obterLista(partidaEncontrada, "reservas");

        int tamanhoEquipe =
                obterPontuacao(partidaEncontrada, "tamanhoEquipe");

        if (tamanhoEquipe <= 0) {
            tamanhoEquipe = 2;
        }

        Intent intent = new Intent(
                ActivityContinuar.this,
                ActivityPlacar.class
        );

        intent.putStringArrayListExtra("time1", time1);
        intent.putStringArrayListExtra("time2", time2);
        intent.putStringArrayListExtra("reservas", reservas);

        intent.putExtra("tamanhoEquipe", tamanhoEquipe);

        intent.putExtra("novaPartida", true);
        intent.putExtra("manterPlacar", manterPlacar);

        intent.putExtra("pontosTime1", pontosTime1);
        intent.putExtra("pontosTime2", pontosTime2);

        // Identifica a partida anterior.
        intent.putExtra(
                "partidaAnteriorId",
                partidaEncontrada.getId()
        );

        startActivity(intent);
    }

    // ABRIR CADASTRO PARA FORMAR NOVOS TIMES
    private void abrirCadastroNovoTime(
            boolean manterPlacar,
            int pontosTime1,
            int pontosTime2) {

        Intent intent = new Intent(
                ActivityContinuar.this,
                ActivityCadastroJogadores.class
        );

        intent.putExtra("novaPartida", true);
        intent.putExtra("formarNovoTime", true);
        intent.putExtra("manterPlacar", manterPlacar);

        intent.putExtra("pontosTime1", pontosTime1);
        intent.putExtra("pontosTime2", pontosTime2);

        if (partidaEncontrada != null) {

            intent.putExtra(
                    "partidaAnteriorId",
                    partidaEncontrada.getId()
            );
        }

        startActivity(intent);
    }

    // LER LISTAS DE JOGADORES DO FIRESTORE
    private ArrayList<String> obterLista(
            DocumentSnapshot documento,
            String campo) {

        ArrayList<String> resultado = new ArrayList<>();

        Object obj = documento.get(campo);

        if (obj instanceof List<?>) {

            List<?> lista = (List<?>) obj;

            for (Object item : lista) {

                if (item instanceof String) {
                    resultado.add((String) item);
                }
            }
        }

        return resultado;
    }

    // LER VALORES NUMÉRICOS DO FIRESTORE
    private int obterPontuacao(
            DocumentSnapshot documento,
            String campo) {

        Long valor = documento.getLong(campo);

        return valor != null ? valor.intValue() : 0;
    }

    // ESCONDER BARRAS DO SISTEMA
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