
package com.example.marca_tento;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.marca_tento.conexao.FirebaseManager;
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

    // Pontos aguardando a escolha do time.
    private int pontosPendentes = 0;

    private ArrayList<String> time1 = new ArrayList<>();
    private ArrayList<String> time2 = new ArrayList<>();
    private ArrayList<String> reservas = new ArrayList<>();

    private int tamanhoEquipe = 2;

    // Configurações de Nova Partida.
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

        // Inicia a conexão com o Firebase.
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

    // Recebe as configurações de Nova Partida ou Continuar.
    private void receberConfiguracoes() {

        novaPartida = getIntent().getBooleanExtra(
                "novaPartida",
                false
        );

        manterPlacar = getIntent().getBooleanExtra(
                "manterPlacar",
                false
        );

        continuarPartida = getIntent().getBooleanExtra(
                "continuarPartida",
                false
        );

        partidaId = getIntent().getStringExtra("partidaId");

        if (partidaId == null) {
            partidaId = getIntent().getStringExtra("partidaAnteriorId");
        }

        partidaAnteriorId = getIntent().getStringExtra(
                "partidaAnteriorId"
        );

        // Nova partida sem preservar a pontuação.
        if (novaPartida && !manterPlacar) {

            pontosTime1 = 0;
            pontosTime2 = 0;

        } else if (novaPartida && manterPlacar) {

            boolean recebeuPontos =
                    getIntent().hasExtra("pontosTime1")
                            && getIntent().hasExtra("pontosTime2");

            if (recebeuPontos) {

                pontosTime1 = getIntent().getIntExtra(
                        "pontosTime1",
                        0
                );

                pontosTime2 = getIntent().getIntExtra(
                        "pontosTime2",
                        0
                );

                pontosTime1 = Math.max(
                        0,
                        Math.min(pontosTime1, PONTOS_PARA_VENCER)
                );

                pontosTime2 = Math.max(
                        0,
                        Math.min(pontosTime2, PONTOS_PARA_VENCER)
                );

            } else {

                pontosTime1 = 0;
                pontosTime2 = 0;

                Toast.makeText(
                        this,
                        "A pontuação anterior não foi recebida.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    private void receberTimes() {

        ArrayList<String> jogadoresTime1 =
                getIntent().getStringArrayListExtra("time1");

        ArrayList<String> jogadoresTime2 =
                getIntent().getStringArrayListExtra("time2");

        ArrayList<String> jogadoresReservas =
                getIntent().getStringArrayListExtra("reservas");

        if (jogadoresTime1 != null) {
            time1 = jogadoresTime1;
        }

        if (jogadoresTime2 != null) {
            time2 = jogadoresTime2;
        }

        if (jogadoresReservas != null) {
            reservas = jogadoresReservas;
        }

        tamanhoEquipe = getIntent().getIntExtra(
                "tamanhoEquipe",
                2
        );

        txtTime1.setText(
                !time1.isEmpty() ? time1.get(0) : "TIME 1"
        );

        txtTime2.setText(
                !time2.isEmpty() ? time2.get(0) : "TIME 2"
        );
    }

    // ==========================================
    // FIREBASE
    // ==========================================

    private void iniciarFirebase() {

        firestore = FirebaseManager.getFirestore();

        FirebaseManager.autenticar(new FirebaseManager.AuthCallback() {

            @Override
            public void onSuccess(String uid) {

                uidUsuario = uid;
                firebasePronto = true;

                iniciarOuRecuperarPartida();
            }

            @Override
            public void onError(Exception erro) {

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

        // Se veio da opção Continuar, atualiza a partida existente.
        if (continuarPartida && partidaId != null
                && !partidaId.trim().isEmpty()) {

            partidaCriada = true;

            salvarPartida();

            Toast.makeText(
                    this,
                    "Partida recuperada!",
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            // Qualquer novo jogo recebe um novo documento.
            criarNovaPartida();
        }
    }

    private void criarNovaPartida() {

        if (!firebasePronto || uidUsuario == null) {
            return;
        }

        Map<String, Object> dados = montarDadosPartida(true);

        firestore.collection("partidas")
                .add(dados)
                .addOnSuccessListener(documentReference -> {

                    partidaId = documentReference.getId();

                    partidaCriada = true;

                    Toast.makeText(
                            ActivityPlacar.this,
                            "Partida salva com sucesso!",
                            Toast.LENGTH_SHORT
                    ).show();

                    // Só encerra a partida anterior depois que
                    // a criação da nova partida for confirmada.
                    encerrarPartidaAnterior();

                    // Salva alguma alteração feita enquanto
                    // o primeiro documento estava sendo criado.
                    if (salvamentoPendente) {
                        salvamentoPendente = false;
                        salvarPartida();
                    }
                })
                .addOnFailureListener(erro -> {

                    Toast.makeText(
                            ActivityPlacar.this,
                            "Erro ao criar partida: "
                                    + erro.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void encerrarPartidaAnterior() {

        if (partidaAnteriorId == null
                || partidaAnteriorId.trim().isEmpty()) {
            return;
        }

        // Evita encerrar o próprio documento atual.
        if (partidaAnteriorId.equals(partidaId)) {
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
                            "A nova partida foi criada, mas não foi "
                                    + "possível encerrar a anterior: "
                                    + erro.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // Monta os dados que serão armazenados.
    private Map<String, Object> montarDadosPartida(
            boolean incluirCriadoEm) {

        Map<String, Object> dados = new HashMap<>();

        ArrayList<String> todosParticipantes = new ArrayList<>();

        todosParticipantes.addAll(time1);
        todosParticipantes.addAll(time2);
        todosParticipantes.addAll(reservas);

        dados.put("time1", new ArrayList<>(time1));
        dados.put("time2", new ArrayList<>(time2));
        dados.put("reservas", new ArrayList<>(reservas));

        dados.put("participantes", todosParticipantes);

        // UID do usuário que criou/está controlando a partida.
        ArrayList<String> participantesUids = new ArrayList<>();
        participantesUids.add(uidUsuario);

        dados.put("participantesUids", participantesUids);

        dados.put("tamanhoEquipe", tamanhoEquipe);
        dados.put("totalJogadores", todosParticipantes.size());

        dados.put("pontosTime1", pontosTime1);
        dados.put("pontosTime2", pontosTime2);

        // Estado do truco.
        dados.put("valorDaMao", valorDaMao);
        dados.put("valorSolicitado", valorSolicitado);
        dados.put("timeQuePediu", timeQuePediu);
        dados.put("pontosPendentes", pontosPendentes);

        // Guarda qual equipe está identificada como NÓS.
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

    // Salva as alterações da partida atual.
    private void salvarPartida() {

        if (!firebasePronto || uidUsuario == null) {
            salvamentoPendente = true;
            return;
        }

        if (!partidaCriada || partidaId == null) {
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

    private void configurarLados() {

        grupoLado.check(R.id.rbTime1Nos);

        grupoLado.setOnCheckedChangeListener((group, checkedId) -> {

            if (checkedId == R.id.rbTime1Nos) {

                txtLadoTime1.setText("NÓS");
                txtLadoTime2.setText("ELES");

            } else if (checkedId == R.id.rbTime2Nos) {

                txtLadoTime1.setText("ELES");
                txtLadoTime2.setText("NÓS");
            }

            salvarPartida();
        });

        txtLadoTime1.setText("NÓS");
        txtLadoTime2.setText("ELES");
    }

    // Identificar qual equipe é NÓS.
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

    // Pedir Truco, Seis, Nove ou Doze.
    private void pedirTruco() {

        if (pontosPendentes > 0) {

            Toast.makeText(
                    this,
                    "Escolha primeiro qual time receberá os pontos!",
                    Toast.LENGTH_SHORT
            ).show();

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

    // Atualizar texto do pedido.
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

    // Correr: armazenar os pontos sem atribuir a um time.
    private void correr() {

        if (valorSolicitado == 0) {

            Toast.makeText(
                    this,
                    "Não existe pedido para correr!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        switch (valorSolicitado) {

            case 3:
                pontosPendentes = 1;
                break;

            case 6:
                pontosPendentes = 3;
                break;

            case 9:
                pontosPendentes = 6;
                break;

            case 12:
                pontosPendentes = 9;
                break;

            default:
                return;
        }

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

    // Adicionar pontos ao time escolhido.
    private void adicionarPontosDaMao(int time) {

        int pontosGanhos;

        if (pontosPendentes > 0) {

            // Utiliza os pontos armazenados pela corrida.
            pontosGanhos = pontosPendentes;

            // Limpa os pontos pendentes.
            pontosPendentes = 0;

        } else {

            // Pontuação normal da mão.
            pontosGanhos = valorSolicitado > 0
                    ? valorSolicitado
                    : 1;
        }

        adicionarPontuacao(time, pontosGanhos);

        reiniciarMao();

        atualizarPlacar();
        atualizarInterfaceTruco();

        salvarPartida();
    }

    // Controle dos 12 pontos.
    private void adicionarPontuacao(int time, int pontosGanhos) {

        if (time == 1) {

            if (pontosTime1 >= PONTOS_PARA_VENCER) {

                pontosTime1 = 0;

            } else {

                pontosTime1 = Math.min(
                        pontosTime1 + pontosGanhos,
                        PONTOS_PARA_VENCER
                );
            }

        } else {

            if (pontosTime2 >= PONTOS_PARA_VENCER) {

                pontosTime2 = 0;

            } else {

                pontosTime2 = Math.min(
                        pontosTime2 + pontosGanhos,
                        PONTOS_PARA_VENCER
                );
            }
        }
    }

    // Reiniciar valor da mão.
    private void reiniciarMao() {

        valorDaMao = 1;
        valorSolicitado = 0;
        timeQuePediu = 0;

        btnCorrer.setVisibility(View.GONE);
    }

    // Diminuir pontos.
    private void diminuirPonto(int time) {

        if (time == 1 && pontosTime1 > 0) {

            pontosTime1--;

        } else if (time == 2 && pontosTime2 > 0) {

            pontosTime2--;
        }

        atualizarPlacar();

        salvarPartida();
    }

    // Atualizar placar.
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

        } else {

            txtStatusPartida.setText(
                    "PARTIDA ATÉ " + PONTOS_PARA_VENCER + " PONTOS"
            );
        }
    }

    // Atualizar interface do Truco e Correr.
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

        // Correr aparece somente durante um pedido.
        btnCorrer.setVisibility(
                valorSolicitado > 0
                        ? View.VISIBLE
                        : View.GONE
        );

        // Não permite outro pedido enquanto houver pontos pendentes.
        btnTruco.setEnabled(
                valorSolicitado < 12 && pontosPendentes == 0
        );

        btnCorrer.setEnabled(valorSolicitado > 0);
    }
}
