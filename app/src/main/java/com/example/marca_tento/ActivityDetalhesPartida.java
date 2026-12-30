package com.example.marca_tento;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.marca_tento.conexao.FirebaseManager;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ActivityDetalhesPartida extends AppCompatActivity {

    private TextView txtStatus, txtData, txtTime1;
    private TextView txtTime2, txtPlacar, txtJogadores;

    private LinearLayout layoutHistoricoRodadas;

    private FirebaseFirestore firestore;
    private String partidaId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhes_partida);

        inicializarComponentes();

        partidaId = getIntent().getStringExtra("partidaId");

        if (partidaId == null || partidaId.trim().isEmpty()) {
            Toast.makeText(this,
                    "Identificação da partida não encontrada.",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        firestore = FirebaseManager.getFirestore();

        carregarPartida();
    }

    private void inicializarComponentes() {

        ImageButton btnVoltar = findViewById(R.id.btnVoltarDetalhes);

        txtStatus = findViewById(R.id.txtStatusDetalhes);
        txtData = findViewById(R.id.txtDataDetalhes);
        txtTime1 = findViewById(R.id.txtTime1Detalhes);
        txtTime2 = findViewById(R.id.txtTime2Detalhes);
        txtPlacar = findViewById(R.id.txtPlacarDetalhes);
        txtJogadores = findViewById(R.id.txtJogadoresDetalhes);

        layoutHistoricoRodadas =
                findViewById(R.id.layoutHistoricoRodadas);

        btnVoltar.setOnClickListener(v -> finish());
    }

    private void carregarPartida() {

        firestore.collection("partidas")
                .document(partidaId)
                .get()
                .addOnSuccessListener(documento -> {

                    if (!documento.exists()) {
                        Toast.makeText(this,
                                "Partida não encontrada.",
                                Toast.LENGTH_LONG).show();
                        finish();
                        return;
                    }

                    exibirDados(documento);
                })
                .addOnFailureListener(erro -> {

                    Toast.makeText(this,
                            "Erro ao carregar partida: "
                                    + erro.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void exibirDados(DocumentSnapshot documento) {

        String status = documento.getString("status");

        txtStatus.setText(
                "Status: " + formatarStatus(status)
        );

        Object data = documento.get("atualizadoEm");

        if (data == null) {
            data = documento.get("criadoEm");
        }

        txtData.setText(
                "Última atualização: "
                        + (data != null ? data.toString() : "Não informada")
        );

        Long pontos1 = documento.getLong("pontosTime1");
        Long pontos2 = documento.getLong("pontosTime2");

        if (pontos1 == null) pontos1 = 0L;
        if (pontos2 == null) pontos2 = 0L;

        txtPlacar.setText(pontos1 + " x " + pontos2);

        List<String> time1 = obterLista(documento, "time1");
        List<String> time2 = obterLista(documento, "time2");
        List<String> reservas = obterLista(documento, "reservas");

        txtTime1.setText(
                "TIME 1\n" + formatarJogadores(time1)
        );

        txtTime2.setText(
                "TIME 2\n" + formatarJogadores(time2)
        );

        StringBuilder jogadores = new StringBuilder();

        jogadores.append("Time 1:\n");
        jogadores.append(formatarJogadores(time1));

        jogadores.append("\n\nTime 2:\n");
        jogadores.append(formatarJogadores(time2));

        if (!reservas.isEmpty()) {
            jogadores.append("\n\nReservas:\n");
            jogadores.append(formatarJogadores(reservas));
        }

        txtJogadores.setText(jogadores.toString());

        carregarHistoricoRodadas(documento);
    }

    private List<String> obterLista(
            DocumentSnapshot documento,
            String campo) {

        List<String> resultado = new ArrayList<>();

        Object valor = documento.get(campo);

        if (valor instanceof List<?>) {

            for (Object item : (List<?>) valor) {

                if (item != null) {
                    resultado.add(item.toString());
                }
            }
        }

        return resultado;
    }

    private String formatarJogadores(List<String> jogadores) {

        if (jogadores == null || jogadores.isEmpty()) {
            return "Não informado";
        }

        StringBuilder texto = new StringBuilder();

        for (String jogador : jogadores) {
            texto.append("• ")
                    .append(jogador)
                    .append("\n");
        }

        return texto.toString().trim();
    }

    private String formatarStatus(String status) {

        if (status == null) {
            return "Não informado";
        }

        switch (status.toUpperCase()) {

            case "EM_ANDAMENTO":
                return "Em andamento";

            case "FINALIZADA":
                return "Finalizada";

            case "EXPIRADA":
                return "Expirada";

            case "ENCERRADA":
                return "Encerrada";

            default:
                return status;
        }
    }

    private void carregarHistoricoRodadas(
            DocumentSnapshot documento) {

        layoutHistoricoRodadas.removeAllViews();

        // A estrutura de eventos por rodada será integrada
        // quando implementarmos o salvamento de cada rodada.

        TextView mensagem = new TextView(this);

        mensagem.setText(
                "O histórico detalhado das rodadas ainda não está disponível."
        );

        mensagem.setTextColor(
                android.graphics.Color.LTGRAY
        );

        mensagem.setTextSize(14);

        mensagem.setPadding(0, 12, 0, 12);

        layoutHistoricoRodadas.addView(mensagem);
    }
}
