
package com.example.marca_tento;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.marca_tento.conexao.FirebaseManager;
import com.example.marca_tento.utils.GeradorID;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ActivityPlacar extends AppCompatActivity {

    private TextView txtTime1;
    private TextView txtTime2;
    private TextView txtLadoTime1;
    private TextView txtLadoTime2;
    private TextView txtPontosTime1;
    private TextView txtPontosTime2;
    private TextView txtStatusPartida;
    private TextView txtValorTime1;
    private TextView txtValorTime2;

    private RadioGroup grupoLado;

    private Button btnMaisTime1;
    private Button btnMaisTime2;
    private Button btnMenosTime1;
    private Button btnMenosTime2;
    private Button btnTruco;
    private Button btnCorrer;

    private int pontosTime1 = 0;
    private int pontosTime2 = 0;

    private static final int PONTOS_PARA_VENCER = 12;

    private int valorDaMao = 1;
    private int valorSolicitado = 0;
    private int timeQuePediu = 0;
    private int pontosPendentes = 0;

    // Dados do pedido que foi corrido.
    private boolean maoFoiCorrida = false;
    private int valorPedidoNaMao = 0;
    private int timeQuePediuNaMao = 0;

    // Time identificado como NÓS.
    private int timeNos = 1;

    // Jogadores.
    private ArrayList<String> time1 = new ArrayList<>();
    private ArrayList<String> time2 = new ArrayList<>();
    private ArrayList<String> reservas = new ArrayList<>();

    private ArrayList<String> time1Ids = new ArrayList<>();
    private ArrayList<String> time2Ids = new ArrayList<>();
    private ArrayList<String> reservasIds = new ArrayList<>();

    private int tamanhoEquipe = 2;

    // Configurações.
    private boolean novaPartida = false;
    private boolean manterPlacar = false;
    private boolean continuarPartida = false;

    // Firebase.
    private FirebaseFirestore firestore;

    private String partidaId = null;
    private String partidaAnteriorId = null;
    private String uidUsuario = null;

    private boolean firebasePronto = false;
    private boolean partidaCriada = false;
    private boolean salvamentoPendente = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_placar);

        inicializarComponentes();

        receberConfiguracoes();
        receberTimes();
        configurarBotoes();
        configurarLados();

        atualizarPlacar();
        atualizarInterfaceTruco();

        iniciarFirebase();
    }

    private void inicializarComponentes() {

        txtTime1 = findViewById(R.id.txtTime1);
        txtTime2 = findViewById(R.id.txtTime2);

        txtLadoTime1 = findViewById(R.id.txtLadoTime1);
        txtLadoTime2 = findViewById(R.id.txtLadoTime2);

        txtPontosTime1 = findViewById(R.id.txtPontosTime1);
        txtPontosTime2 = findViewById(R.id.txtPontosTime2);

        txtStatusPartida = findViewById(R.id.txtStatusPartida);

        txtValorTime1 = findViewById(R.id.txtValorTime1);
        txtValorTime2 = findViewById(R.id.txtValorTime2);

        grupoLado = findViewById(R.id.grupoLado);

        btnMaisTime1 = findViewById(R.id.btnMaisTime1);
        btnMaisTime2 = findViewById(R.id.btnMaisTime2);

        btnMenosTime1 = findViewById(R.id.btnMenosTime1);
        btnMenosTime2 = findViewById(R.id.btnMenosTime2);

        btnTruco = findViewById(R.id.btnTruco);
        btnCorrer = findViewById(R.id.btnCorrer);
    }

    // ==========================================
    // RECEBER CONFIGURAÇÕES
    // ==========================================

    private void receberConfiguracoes() {

        novaPartida = getIntent().getBooleanExtra(
                "novaPartida", false
        );

        manterPlacar = getIntent().getBooleanExtra(
                "manterPlacar", false
        );

        continuarPartida = getIntent().getBooleanExtra(
                "continuarPartida", false
        );

        partidaId = getIntent().getStringExtra("partidaId");

        partidaAnteriorId = getIntent().getStringExtra(
                "partidaAnteriorId"
        );

        if (continuarPartida) {

            novaPartida = false;
            manterPlacar = false;
            partidaAnteriorId = null;

            pontosTime1 = getIntent().getIntExtra("pontosTime1", 0);
            pontosTime2 = getIntent().getIntExtra("pontosTime2", 0);

            valorDaMao = getIntent().getIntExtra("valorDaMao", 1);
            valorSolicitado = getIntent().getIntExtra("valorSolicitado", 0);
            timeQuePediu = getIntent().getIntExtra("timeQuePediu", 0);
            pontosPendentes = getIntent().getIntExtra("pontosPendentes", 0);

            maoFoiCorrida = getIntent().getBooleanExtra(
                    "maoFoiCorrida", false
            );

            valorPedidoNaMao = getIntent().getIntExtra(
                    "valorPedidoNaMao", 0
            );

            timeQuePediuNaMao = getIntent().getIntExtra(
                    "timeQuePediuNaMao", 0
            );

            timeNos = getIntent().getIntExtra("timeNos", 1);

            validarConfiguracoesTruco();

        } else if (novaPartida && manterPlacar) {

            pontosTime1 = getIntent().getIntExtra("pontosTime1", 0);
            pontosTime2 = getIntent().getIntExtra("pontosTime2", 0);

            validarPontuacao();

            reiniciarEstadoTruco();
            timeNos = 1;

        } else {

            pontosTime1 = 0;
            pontosTime2 = 0;

            reiniciarEstadoTruco();
            timeNos = 1;
        }

        if (!novaPartida) {
            partidaAnteriorId = null;
        }
    }

    private void validarConfiguracoesTruco() {

        validarPontuacao();

        if (valorDaMao <= 0) {
            valorDaMao = 1;
        }

        if (timeNos != 1 && timeNos != 2) {
            timeNos = 1;
        }

        if (valorSolicitado != 0
                && valorSolicitado != 3
                && valorSolicitado != 6
                && valorSolicitado != 9
                && valorSolicitado != 12) {
            valorSolicitado = 0;
        }

        if (timeQuePediu != 1 && timeQuePediu != 2) {
            timeQuePediu = 0;
        }

        if (pontosPendentes < 0) {
            pontosPendentes = 0;
        }

        if (valorPedidoNaMao != 0
                && valorPedidoNaMao != 3
                && valorPedidoNaMao != 6
                && valorPedidoNaMao != 9
                && valorPedidoNaMao != 12) {
            valorPedidoNaMao = 0;
        }

        if (timeQuePediuNaMao != 1
                && timeQuePediuNaMao != 2) {
            timeQuePediuNaMao = 0;
        }

        if (pontosPendentes == 0) {
            maoFoiCorrida = false;
            valorPedidoNaMao = 0;
            timeQuePediuNaMao = 0;
        }
    }

    private void validarPontuacao() {

        pontosTime1 = Math.max(
                0,
                Math.min(pontosTime1, PONTOS_PARA_VENCER)
        );

        pontosTime2 = Math.max(
                0,
                Math.min(pontosTime2, PONTOS_PARA_VENCER)
        );
    }

    // ==========================================
    // RECEBER JOGADORES E IDS
    // ==========================================

    private void receberTimes() {

        ArrayList<String> jogadoresTime1 =
                getIntent().getStringArrayListExtra("time1");

        ArrayList<String> jogadoresTime2 =
                getIntent().getStringArrayListExtra("time2");

        ArrayList<String> jogadoresReservas =
                getIntent().getStringArrayListExtra("reservas");

        ArrayList<String> idsTime1 =
                getIntent().getStringArrayListExtra("time1Ids");

        ArrayList<String> idsTime2 =
                getIntent().getStringArrayListExtra("time2Ids");

        ArrayList<String> idsReservas =
                getIntent().getStringArrayListExtra("reservasIds");

        if (jogadoresTime1 != null) {
            time1 = jogadoresTime1;
        }

        if (jogadoresTime2 != null) {
            time2 = jogadoresTime2;
        }

        if (jogadoresReservas != null) {
            reservas = jogadoresReservas;
        }

        if (idsTime1 != null) {
            time1Ids = idsTime1;
        }

        if (idsTime2 != null) {
            time2Ids = idsTime2;
        }

        if (idsReservas != null) {
            reservasIds = idsReservas;
        }

        ajustarQuantidadeIds(time1Ids, time1.size());
        ajustarQuantidadeIds(time2Ids, time2.size());
        ajustarQuantidadeIds(reservasIds, reservas.size());

        tamanhoEquipe = getIntent().getIntExtra(
                "tamanhoEquipe", 2
        );

        txtTime1.setText(
                !time1.isEmpty() ? time1.get(0) : "TIME 1"
        );

        txtTime2.setText(
                !time2.isEmpty() ? time2.get(0) : "TIME 2"
        );
    }

    private void ajustarQuantidadeIds(
            ArrayList<String> ids,
            int quantidadeJogadores) {

        while (ids.size() < quantidadeJogadores) {
            ids.add("");
        }

        while (ids.size() > quantidadeJogadores) {
            ids.remove(ids.size() - 1);
        }
    }

    // ==========================================
    // FIREBASE
    // ==========================================

    private void iniciarFirebase() {

        firestore = FirebaseManager.getFirestore();

        FirebaseManager.autenticar(new FirebaseManager.AuthCallback() {

            @Override
            public void onSuccess(String uid) {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                uidUsuario = uid;
                firebasePronto = true;

                iniciarOuRecuperarPartida();
            }

            @Override
            public void onError(Exception erro) {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                Toast.makeText(
                        ActivityPlacar.this,
                        "Erro ao conectar ao Firebase: "
                                + erro.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void iniciarOuRecuperarPartida() {

        if (continuarPartida) {

            if (partidaId == null || partidaId.trim().isEmpty()) {

                Toast.makeText(
                        this,
                        "Não foi possível identificar a partida.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            verificarPartidaExistente();
            return;
        }

        criarNovaPartida();
    }

    private void verificarPartidaExistente() {

        firestore.collection("partidas")
                .document(partidaId)
                .get()
                .addOnSuccessListener(documento -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (!documento.exists()) {

                        Toast.makeText(
                                this,
                                "A partida não foi encontrada no Firebase.",
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    if (time1Ids.isEmpty()) {
                        time1Ids = recuperarListaIds(
                                documento, "time1Ids"
                        );
                    }

                    if (time2Ids.isEmpty()) {
                        time2Ids = recuperarListaIds(
                                documento, "time2Ids"
                        );
                    }

                    if (reservasIds.isEmpty()) {
                        reservasIds = recuperarListaIds(
                                documento, "reservasIds"
                        );
                    }

                    ajustarQuantidadeIds(time1Ids, time1.size());
                    ajustarQuantidadeIds(time2Ids, time2.size());
                    ajustarQuantidadeIds(reservasIds, reservas.size());

                    // Recupera o estado salvo do Truco.
                    pontosTime1 = obterInteiro(
                            documento, "pontosTime1", pontosTime1
                    );

                    pontosTime2 = obterInteiro(
                            documento, "pontosTime2", pontosTime2
                    );

                    valorDaMao = obterInteiro(
                            documento, "valorDaMao", valorDaMao
                    );

                    valorSolicitado = obterInteiro(
                            documento, "valorSolicitado", valorSolicitado
                    );

                    timeQuePediu = obterInteiro(
                            documento, "timeQuePediu", timeQuePediu
                    );

                    pontosPendentes = obterInteiro(
                            documento, "pontosPendentes", pontosPendentes
                    );

                    maoFoiCorrida = obterBooleano(
                            documento, "maoFoiCorrida", maoFoiCorrida
                    );

                    valorPedidoNaMao = obterInteiro(
                            documento, "valorPedidoNaMao", valorPedidoNaMao
                    );

                    timeQuePediuNaMao = obterInteiro(
                            documento, "timeQuePediuNaMao", timeQuePediuNaMao
                    );

                    timeNos = obterInteiro(
                            documento, "timeNos", timeNos
                    );

                    validarConfiguracoesTruco();

                    partidaCriada = true;

                    atualizarPlacar();
                    atualizarInterfaceTruco();
                    configurarRadioLado();

                    Toast.makeText(
                            this,
                            "Partida recuperada!",
                            Toast.LENGTH_SHORT
                    ).show();

                    salvarPartida();
                })
                .addOnFailureListener(erro -> {

                    Toast.makeText(
                            this,
                            "Erro ao recuperar partida: "
                                    + erro.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private int obterInteiro(
            DocumentSnapshot documento,
            String campo,
            int valorPadrao) {

        Long valor = documento.getLong(campo);

        return valor != null ? valor.intValue() : valorPadrao;
    }

    private boolean obterBooleano(
            DocumentSnapshot documento,
            String campo,
            boolean valorPadrao) {

        Boolean valor = documento.getBoolean(campo);

        return valor != null ? valor : valorPadrao;
    }

    private ArrayList<String> recuperarListaIds(
            DocumentSnapshot documento,
            String campo) {

        ArrayList<String> lista = new ArrayList<>();

        Object valor = documento.get(campo);

        if (valor instanceof ArrayList<?>) {

            ArrayList<?> dados = (ArrayList<?>) valor;

            for (Object item : dados) {

                if (item instanceof String) {
                    lista.add((String) item);
                } else {
                    lista.add("");
                }
            }
        }

        return lista;
    }

    // ==========================================
    // CRIAR NOVA PARTIDA
    // ==========================================

    private void criarNovaPartida() {

        if (!firebasePronto || uidUsuario == null) {
            return;
        }

        if (partidaCriada) {
            return;
        }

        String novoId = GeradorID.gerarPartidaId();

        partidaId = novoId;

        Map<String, Object> dados = montarDadosPartida(true);

        dados.put("partidaId", novoId);

        firestore.collection("partidas")
                .document(novoId)
                .set(dados)
                .addOnSuccessListener(unused -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    partidaId = novoId;
                    partidaCriada = true;

                    Toast.makeText(
                            ActivityPlacar.this,
                            "Partida salva com sucesso!",
                            Toast.LENGTH_SHORT
                    ).show();

                    if (novaPartida) {
                        encerrarPartidaAnterior();
                    }

                    if (salvamentoPendente) {
                        salvamentoPendente = false;
                        salvarPartida();
                    }
                })
                .addOnFailureListener(erro -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    partidaId = null;

                    Toast.makeText(
                            ActivityPlacar.this,
                            "Erro ao criar partida: "
                                    + erro.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // ==========================================
    // ENCERRAR PARTIDA ANTERIOR
    // ==========================================

    private void encerrarPartidaAnterior() {

        if (!novaPartida) {
            return;
        }

        if (partidaAnteriorId == null
                || partidaAnteriorId.trim().isEmpty()) {
            return;
        }

        if (partidaId == null
                || partidaAnteriorId.equals(partidaId)) {
            return;
        }

        firestore.collection("partidas")
                .document(partidaAnteriorId)
                .update(
                        "status", "ENCERRADA",
                        "atualizadoEm", FieldValue.serverTimestamp()
                )
                .addOnFailureListener(erro -> {

                    Toast.makeText(
                            ActivityPlacar.this,
                            "Não foi possível encerrar a partida anterior: "
                                    + erro.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // ==========================================
    // MONTAR DADOS DA PARTIDA
    // ==========================================

    private Map<String, Object> montarDadosPartida(
            boolean incluirCriadoEm) {

        Map<String, Object> dados = new HashMap<>();

        ArrayList<String> todosParticipantes = new ArrayList<>();

        todosParticipantes.addAll(time1);
        todosParticipantes.addAll(time2);
        todosParticipantes.addAll(reservas);

        dados.put("partidaId", partidaId);

        dados.put("time1", new ArrayList<>(time1));
        dados.put("time2", new ArrayList<>(time2));
        dados.put("reservas", new ArrayList<>(reservas));

        dados.put("participantes", todosParticipantes);

        dados.put("time1Ids", new ArrayList<>(time1Ids));
        dados.put("time2Ids", new ArrayList<>(time2Ids));
        dados.put("reservasIds", new ArrayList<>(reservasIds));

        ArrayList<String> participantesUids = new ArrayList<>();
        participantesUids.add(uidUsuario);

        dados.put("participantesUids", participantesUids);

        dados.put("tamanhoEquipe", tamanhoEquipe);
        dados.put("totalJogadores", todosParticipantes.size());

        dados.put("pontosTime1", pontosTime1);
        dados.put("pontosTime2", pontosTime2);

        dados.put("valorDaMao", valorDaMao);
        dados.put("valorSolicitado", valorSolicitado);
        dados.put("timeQuePediu", timeQuePediu);
        dados.put("pontosPendentes", pontosPendentes);

        dados.put("maoFoiCorrida", maoFoiCorrida);
        dados.put("valorPedidoNaMao", valorPedidoNaMao);
        dados.put("timeQuePediuNaMao", timeQuePediuNaMao);

        dados.put("timeNos", obterTimeNos());

        dados.put("status", "EM_ANDAMENTO");

        dados.put(
                "atualizadoEm",
                FieldValue.serverTimestamp()
        );

        if (incluirCriadoEm) {
            dados.put(
                    "criadoEm",
                    FieldValue.serverTimestamp()
            );
        }

        return dados;
    }

    // ==========================================
    // SALVAR PARTIDA
    // ==========================================

    private void salvarPartida() {

        if (!firebasePronto || uidUsuario == null) {
            salvamentoPendente = true;
            return;
        }

        if (!partidaCriada
                || partidaId == null
                || partidaId.trim().isEmpty()) {

            salvamentoPendente = true;
            return;
        }

        Map<String, Object> dados = montarDadosPartida(false);

        firestore.collection("partidas")
                .document(partidaId)
                .set(dados, SetOptions.merge())
                .addOnFailureListener(erro -> {

                    Toast.makeText(
                            ActivityPlacar.this,
                            "Erro ao salvar partida: "
                                    + erro.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // ==========================================
    // BOTÕES
    // ==========================================

    private void configurarBotoes() {

        btnMaisTime1.setOnClickListener(v ->
                adicionarPontosDaMao(1));

        btnMaisTime2.setOnClickListener(v ->
                adicionarPontosDaMao(2));

        btnMenosTime1.setOnClickListener(v ->
                diminuirPonto(1));

        btnMenosTime2.setOnClickListener(v ->
                diminuirPonto(2));

        btnTruco.setOnClickListener(v ->
                pedirTruco());

        btnCorrer.setOnClickListener(v ->
                correr());
    }

    // ==========================================
    // NÓS E ELES
    // ==========================================

    private void configurarLados() {

        configurarRadioLado();

        grupoLado.setOnCheckedChangeListener((group, checkedId) -> {

            atualizarLados();
            salvarPartida();
        });
    }

    private void configurarRadioLado() {

        if (timeNos == 2) {
            grupoLado.check(R.id.rbTime2Nos);
        } else {
            grupoLado.check(R.id.rbTime1Nos);
        }

        atualizarLados();
    }

    private void atualizarLados() {

        if (grupoLado.getCheckedRadioButtonId()
                == R.id.rbTime1Nos) {

            txtLadoTime1.setText("NÓS");
            txtLadoTime2.setText("ELES");

            timeNos = 1;

        } else if (grupoLado.getCheckedRadioButtonId()
                == R.id.rbTime2Nos) {

            txtLadoTime1.setText("ELES");
            txtLadoTime2.setText("NÓS");

            timeNos = 2;
        }
    }

    private int obterTimeNos() {

        if (grupoLado.getCheckedRadioButtonId()
                == R.id.rbTime1Nos) {
            return 1;
        }

        return 2;
    }

    // ==========================================
    // TRUCO
    // ==========================================

    private void pedirTruco() {

        if (pontosPendentes > 0) {

            Toast.makeText(
                    this,
                    "Escolha primeiro qual time receberá os pontos!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (pontosTime1 >= PONTOS_PARA_VENCER
                || pontosTime2 >= PONTOS_PARA_VENCER) {
            return;
        }

        if (valorSolicitado == 0) {

            valorSolicitado = 3;

        } else if (valorSolicitado == 3) {

            valorSolicitado = 6;

        } else if (valorSolicitado == 6) {

            valorSolicitado = 9;

        } else if (valorSolicitado == 9) {

            valorSolicitado = 12;

        } else {

            Toast.makeText(
                    this,
                    "A mão já está valendo 12 pontos!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        timeQuePediu = obterTimeNos();

        atualizarInterfaceTruco();
        atualizarStatusPedido();

        salvarPartida();
    }

    private void atualizarStatusPedido() {

        String nomePedido;

        if (valorSolicitado == 3) {
            nomePedido = "TRUCO";
        } else if (valorSolicitado == 6) {
            nomePedido = "SEIS";
        } else if (valorSolicitado == 9) {
            nomePedido = "NOVE";
        } else {
            nomePedido = "DOZE";
        }

        txtStatusPartida.setText(
                nomePedido + " PEDIDO! MÃO VALENDO "
                        + valorSolicitado + " PONTOS"
        );
    }

    // ==========================================
    // CORRER
    // ==========================================

    private void correr() {

        if (valorSolicitado == 0) {

            Toast.makeText(
                    this,
                    "Não existe pedido para correr!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int pontosDaCorrida;

        switch (valorSolicitado) {

            case 3:
                pontosDaCorrida = 1;
                break;

            case 6:
                pontosDaCorrida = 3;
                break;

            case 9:
                pontosDaCorrida = 6;
                break;

            case 12:
                pontosDaCorrida = 9;
                break;

            default:
                Toast.makeText(
                        this,
                        "Valor de Truco inválido.",
                        Toast.LENGTH_SHORT
                ).show();
                return;
        }

        // Guarda os dados para identificar a mão no histórico
        // e permitir recuperar a partida com pontos pendentes.
        maoFoiCorrida = true;
        valorPedidoNaMao = valorSolicitado;
        timeQuePediuNaMao = timeQuePediu;

        pontosPendentes = pontosDaCorrida;

        // Reinicia o pedido, mas NÃO apaga os pontos pendentes.
        reiniciarMao();

        atualizarPlacar();
        atualizarInterfaceTruco();

        txtStatusPartida.setText(
                "CORREU! ESCOLHA O TIME QUE RECEBERÁ "
                        + pontosPendentes + " PONTO(S)"
        );

        Toast.makeText(
                this,
                "Escolha o time que receberá "
                        + pontosPendentes + " ponto(s).",
                Toast.LENGTH_LONG
        ).show();

        salvarPartida();
    }

    // ==========================================
    // ADICIONAR PONTOS DA MÃO
    // ==========================================

    private void adicionarPontosDaMao(int time) {

        if (time != 1 && time != 2) {
            return;
        }

        if (pontosTime1 >= PONTOS_PARA_VENCER
                || pontosTime2 >= PONTOS_PARA_VENCER) {

            Toast.makeText(
                    this,
                    "A partida já chegou aos 12 pontos.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int pontosGanhos;

        if (pontosPendentes > 0) {

            // Pontos de uma mão corrida.
            pontosGanhos = pontosPendentes;

        } else {

            // Pontos de uma mão normal.
            pontosGanhos = valorSolicitado > 0
                    ? valorSolicitado
                    : 1;
        }

        // O botão pressionado define quem recebe os pontos.
        // Não importa qual time pediu o Truco.
        adicionarPontuacao(time, pontosGanhos);

        // Limpa os pontos pendentes somente depois da escolha.
        pontosPendentes = 0;

        maoFoiCorrida = false;
        valorPedidoNaMao = 0;
        timeQuePediuNaMao = 0;

        reiniciarMao();

        atualizarPlacar();
        atualizarInterfaceTruco();

        verificarVencedor();

        salvarPartida();
    }

    // ==========================================
    // ADICIONAR PONTUAÇÃO
    // ==========================================

    private void adicionarPontuacao(int time, int pontosGanhos) {

        if (pontosGanhos <= 0) {
            return;
        }

        if (time == 1) {

            pontosTime1 = Math.min(
                    pontosTime1 + pontosGanhos,
                    PONTOS_PARA_VENCER
            );

        } else if (time == 2) {

            pontosTime2 = Math.min(
                    pontosTime2 + pontosGanhos,
                    PONTOS_PARA_VENCER
            );
        }
    }

    // ==========================================
    // VERIFICAR VENCEDOR
    // ==========================================

    private void verificarVencedor() {

        if (pontosTime1 >= PONTOS_PARA_VENCER) {

            pontosTime1 = PONTOS_PARA_VENCER;

            txtStatusPartida.setText("TIME 1 VENCEU A PARTIDA!");

            bloquearControles();

            Toast.makeText(
                    this,
                    "TIME 1 VENCEU!",
                    Toast.LENGTH_LONG
            ).show();

            salvarPartida();

        } else if (pontosTime2 >= PONTOS_PARA_VENCER) {

            pontosTime2 = PONTOS_PARA_VENCER;

            txtStatusPartida.setText("TIME 2 VENCEU A PARTIDA!");

            bloquearControles();

            Toast.makeText(
                    this,
                    "TIME 2 VENCEU!",
                    Toast.LENGTH_LONG
            ).show();

            salvarPartida();
        }
    }

    private void bloquearControles() {

        btnMaisTime1.setEnabled(false);
        btnMaisTime2.setEnabled(false);

        btnMenosTime1.setEnabled(false);
        btnMenosTime2.setEnabled(false);

        btnTruco.setEnabled(false);
        btnCorrer.setEnabled(false);
    }

    // ==========================================
    // REINICIAR MÃO
    // ==========================================

    private void reiniciarMao() {

        valorDaMao = 1;
        valorSolicitado = 0;
        timeQuePediu = 0;

        btnCorrer.setVisibility(View.GONE);
    }

    private void reiniciarEstadoTruco() {

        valorDaMao = 1;
        valorSolicitado = 0;
        timeQuePediu = 0;
        pontosPendentes = 0;

        maoFoiCorrida = false;
        valorPedidoNaMao = 0;
        timeQuePediuNaMao = 0;
    }

    // ==========================================
    // DIMINUIR PONTOS
    // ==========================================

    private void diminuirPonto(int time) {

        if (time == 1 && pontosTime1 > 0) {

            pontosTime1--;

        } else if (time == 2 && pontosTime2 > 0) {

            pontosTime2--;
        }

        atualizarPlacar();
        atualizarInterfaceTruco();

        salvarPartida();
    }

    // ==========================================
    // ATUALIZAÇÃO DO PLACAR
    // ==========================================

    private void atualizarPlacar() {

        txtPontosTime1.setText(
                String.valueOf(pontosTime1)
        );

        txtPontosTime2.setText(
                String.valueOf(pontosTime2)
        );

        if (pontosPendentes > 0) {

            txtStatusPartida.setText(
                    "CORREU! ESCOLHA O TIME QUE RECEBERÁ "
                            + pontosPendentes + " PONTO(S)"
            );

        } else if (valorSolicitado > 0) {

            atualizarStatusPedido();

        } else if (pontosTime1 >= PONTOS_PARA_VENCER) {

            txtStatusPartida.setText("TIME 1 VENCEU A PARTIDA!");

        } else if (pontosTime2 >= PONTOS_PARA_VENCER) {

            txtStatusPartida.setText("TIME 2 VENCEU A PARTIDA!");

        } else {

            txtStatusPartida.setText(
                    "PARTIDA ATÉ " + PONTOS_PARA_VENCER + " PONTOS"
            );
        }
    }

    // ==========================================
    // ATUALIZAR INTERFACE DO TRUCO
    // ==========================================

    private void atualizarInterfaceTruco() {

        if (valorSolicitado == 3) {

            btnTruco.setText("♥ PEDIR 6 ♥");

        } else if (valorSolicitado == 6) {

            btnTruco.setText("♥ PEDIR 9 ♥");

        } else if (valorSolicitado == 9) {

            btnTruco.setText("♥ PEDIR 12 ♥");

        } else if (valorSolicitado == 12) {

            btnTruco.setText("♥ MÃO VALENDO 12 ♥");

        } else {

            btnTruco.setText("♥ TRUUUCO! ♥");
        }

        int valorExibido = valorSolicitado > 0
                ? valorSolicitado
                : 1;

        txtValorTime1.setText(
                String.valueOf(valorExibido)
        );

        txtValorTime2.setText(
                String.valueOf(valorExibido)
        );

        btnCorrer.setVisibility(
                valorSolicitado > 0
                        ? View.VISIBLE
                        : View.GONE
        );

        boolean partidaFinalizada =
                pontosTime1 >= PONTOS_PARA_VENCER
                        || pontosTime2 >= PONTOS_PARA_VENCER;

        btnTruco.setEnabled(
                valorSolicitado < 12
                        && pontosPendentes == 0
                        && !partidaFinalizada
        );

        btnCorrer.setEnabled(
                valorSolicitado > 0
                        && !partidaFinalizada
        );

        btnMaisTime1.setEnabled(!partidaFinalizada);
        btnMaisTime2.setEnabled(!partidaFinalizada);
        btnMenosTime1.setEnabled(!partidaFinalizada);
        btnMenosTime2.setEnabled(!partidaFinalizada);
    }
}
