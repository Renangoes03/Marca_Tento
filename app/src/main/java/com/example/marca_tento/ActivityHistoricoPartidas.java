
package com.example.marca_tento;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.marca_tento.conexao.FirebaseManager;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ActivityHistoricoPartidas extends AppCompatActivity {

    private RecyclerView recyclerHistoricoPartidas;
    private LinearLayout layoutHistoricoVazio;
    private ImageButton btnVoltarHistorico;

    private FirebaseFirestore firestore;

    private final List<PartidaHistorico> partidas = new ArrayList<>();

    private HistoricoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_historico_partidas);

        inicializarComponentes();
        configurarRecyclerView();
        configurarBotoes();
        carregarHistorico();
    }

    private void inicializarComponentes() {

        recyclerHistoricoPartidas = findViewById(
                R.id.recyclerHistoricoPartidas
        );

        layoutHistoricoVazio = findViewById(
                R.id.layoutHistoricoVazio
        );

        btnVoltarHistorico = findViewById(
                R.id.btnVoltarHistorico
        );
    }

    private void configurarRecyclerView() {

        recyclerHistoricoPartidas.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new HistoricoAdapter(partidas);

        recyclerHistoricoPartidas.setAdapter(adapter);
    }

    private void configurarBotoes() {

        btnVoltarHistorico.setOnClickListener(v -> finish());
    }

    // ==========================================
    // CARREGAR HISTÓRICO DO FIREBASE
    // ==========================================

    private void carregarHistorico() {

        firestore = FirebaseManager.getFirestore();

        FirebaseManager.autenticar(
                new FirebaseManager.AuthCallback() {

                    @Override
                    public void onSuccess(String uid) {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        buscarPartidas(uid);
                    }

                    @Override
                    public void onError(Exception erro) {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        Toast.makeText(
                                ActivityHistoricoPartidas.this,
                                "Erro na autenticação: "
                                        + erro.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();

                        atualizarEstadoVazio();
                    }
                }
        );
    }

    private void buscarPartidas(String uid) {

        firestore.collection("partidas")
                .whereArrayContains("participantesUids", uid)
                .get()
                .addOnSuccessListener(resultado -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    partidas.clear();

                    for (DocumentSnapshot documento : resultado) {

                        PartidaHistorico partida =
                                converterDocumento(documento);

                        partidas.add(partida);
                    }

                    // Partidas mais recentes primeiro.
                    Collections.sort(
                            partidas,
                            (p1, p2) -> Long.compare(
                                    p2.dataOrdenacao,
                                    p1.dataOrdenacao
                            )
                    );

                    adapter.notifyDataSetChanged();

                    atualizarEstadoVazio();
                })
                .addOnFailureListener(erro -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    Toast.makeText(
                            ActivityHistoricoPartidas.this,
                            "Erro ao carregar histórico: "
                                    + erro.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                    atualizarEstadoVazio();
                });
    }

    // ==========================================
    // CONVERTER DOCUMENTO
    // ==========================================

    private PartidaHistorico converterDocumento(
            DocumentSnapshot documento) {

        PartidaHistorico partida = new PartidaHistorico();

        partida.id = documento.getId();

        partida.status = documento.getString("status");

        if (partida.status == null) {
            partida.status = "EM_ANDAMENTO";
        }

        partida.time1 = recuperarNomes(
                documento,
                "time1"
        );

        partida.time2 = recuperarNomes(
                documento,
                "time2"
        );

        partida.reservas = recuperarNomes(
                documento,
                "reservas"
        );

        partida.pontosTime1 = recuperarNumero(
                documento,
                "pontosTime1"
        );

        partida.pontosTime2 = recuperarNumero(
                documento,
                "pontosTime2"
        );

        Timestamp data = documento.getTimestamp("atualizadoEm");

        if (data == null) {
            data = documento.getTimestamp("criadoEm");
        }

        if (data != null) {

            partida.dataOrdenacao = data.toDate().getTime();

            SimpleDateFormat formato =
                    new SimpleDateFormat(
                            "dd/MM/yyyy HH:mm",
                            new Locale("pt", "BR")
                    );

            partida.dataFormatada = formato.format(
                    data.toDate()
            );

        } else {

            partida.dataOrdenacao = 0;
            partida.dataFormatada = "Data não disponível";
        }

        return partida;
    }

    private ArrayList<String> recuperarNomes(
            DocumentSnapshot documento,
            String campo) {

        ArrayList<String> nomes = new ArrayList<>();

        Object valor = documento.get(campo);

        if (valor instanceof List<?>) {

            List<?> lista = (List<?>) valor;

            for (Object item : lista) {

                if (item instanceof String) {
                    nomes.add((String) item);
                }
            }
        }

        return nomes;
    }

    private int recuperarNumero(
            DocumentSnapshot documento,
            String campo) {

        Object valor = documento.get(campo);

        if (valor instanceof Number) {
            return ((Number) valor).intValue();
        }

        return 0;
    }

    // ==========================================
    // ESTADO VAZIO
    // ==========================================

    private void atualizarEstadoVazio() {

        boolean vazio = partidas.isEmpty();

        layoutHistoricoVazio.setVisibility(
                vazio ? View.VISIBLE : View.GONE
        );

        recyclerHistoricoPartidas.setVisibility(
                vazio ? View.GONE : View.VISIBLE
        );
    }

    // ==========================================
    // MODELO DO HISTÓRICO
    // ==========================================

    private static class PartidaHistorico {

        String id;
        String status;
        String dataFormatada;

        long dataOrdenacao;

        int pontosTime1;
        int pontosTime2;

        ArrayList<String> time1 = new ArrayList<>();
        ArrayList<String> time2 = new ArrayList<>();
        ArrayList<String> reservas = new ArrayList<>();
    }

    // ==========================================
    // ADAPTER
    // ==========================================

    private class HistoricoAdapter
            extends RecyclerView.Adapter<HistoricoAdapter.PartidaViewHolder> {

        private final List<PartidaHistorico> lista;

        HistoricoAdapter(List<PartidaHistorico> lista) {
            this.lista = lista;
        }

        @Override
        public PartidaViewHolder onCreateViewHolder(
                ViewGroup parent,
                int viewType) {

            LinearLayout card = new LinearLayout(
                    parent.getContext()
            );

            card.setOrientation(LinearLayout.VERTICAL);

            card.setPadding(18, 16, 18, 16);

            GradientDrawable fundo = new GradientDrawable();
            fundo.setColor(Color.rgb(16, 43, 34));
            fundo.setCornerRadius(22);
            fundo.setStroke(
                    1,
                    Color.rgb(55, 76, 62)
            );

            card.setBackground(fundo);

            RecyclerView.LayoutParams parametros =
                    new RecyclerView.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            parametros.bottomMargin = 16;

            card.setLayoutParams(parametros);

            return new PartidaViewHolder(card);
        }

        @Override
        public void onBindViewHolder(
                PartidaViewHolder holder,
                int position) {

            PartidaHistorico partida = lista.get(position);

            holder.card.removeAllViews();

            holder.card.setOnClickListener(v -> {

                Intent intent = new Intent(
                        ActivityHistoricoPartidas.this,
                        ActivityDetalhesPartida.class
                );

                intent.putExtra("partidaId", partida.id);

                startActivity(intent);
            });

            TextView titulo = criarTexto(
                    "PARTIDA " + (position + 1),
                    16,
                    Color.rgb(213, 183, 122),
                    true
            );

            holder.card.addView(titulo);

            TextView status = criarTexto(
                    formatarStatus(partida.status),
                    13,
                    obterCorStatus(partida.status),
                    true
            );

            status.setPadding(0, 8, 0, 8);

            holder.card.addView(status);

            TextView data = criarTexto(
                    partida.dataFormatada,
                    12,
                    Color.LTGRAY,
                    false
            );

            holder.card.addView(data);

            TextView placar = criarTexto(
                    partida.pontosTime1
                            + "       X       "
                            + partida.pontosTime2,
                    27,
                    Color.WHITE,
                    true
            );

            placar.setGravity(Gravity.CENTER);
            placar.setPadding(0, 16, 0, 16);

            holder.card.addView(placar);

            TextView time1 = criarTexto(
                    "TIME 1\n" + formatarJogadores(partida.time1),
                    14,
                    Color.WHITE,
                    true
            );

            time1.setPadding(0, 4, 0, 10);

            holder.card.addView(time1);

            TextView time2 = criarTexto(
                    "TIME 2\n" + formatarJogadores(partida.time2),
                    14,
                    Color.WHITE,
                    true
            );

            time2.setPadding(0, 4, 0, 10);

            holder.card.addView(time2);

            if (!partida.reservas.isEmpty()) {

                TextView reservas = criarTexto(
                        "RESERVAS\n"
                                + formatarJogadores(partida.reservas),
                        12,
                        Color.rgb(213, 183, 122),
                        false
                );

                reservas.setPadding(0, 8, 0, 0);

                holder.card.addView(reservas);
            }

            TextView identificador = criarTexto(
                    "ID: " + partida.id,
                    10,
                    Color.GRAY,
                    false
            );

            identificador.setPadding(0, 12, 0, 0);

            holder.card.addView(identificador);
        }

        @Override
        public int getItemCount() {
            return lista.size();
        }

        private String formatarJogadores(
                ArrayList<String> jogadores) {

            if (jogadores == null || jogadores.isEmpty()) {
                return "Jogadores não informados";
            }

            StringBuilder resultado = new StringBuilder();

            for (int i = 0; i < jogadores.size(); i++) {

                resultado.append(jogadores.get(i));

                if (i < jogadores.size() - 1) {
                    resultado.append(", ");
                }
            }

            return resultado.toString();
        }

        private String formatarStatus(String status) {

            if (status == null) {
                return "STATUS DESCONHECIDO";
            }

            switch (status) {

                case "EM_ANDAMENTO":
                    return "EM ANDAMENTO";

                case "FINALIZADA":
                    return "FINALIZADA";

                case "EXPIRADA":
                    return "EXPIRADA";

                case "ENCERRADA":
                    return "ENCERRADA";

                default:
                    return status.replace("_", " ");
            }
        }

        private int obterCorStatus(String status) {

            if ("EM_ANDAMENTO".equals(status)) {
                return Color.rgb(100, 220, 140);
            }

            if ("FINALIZADA".equals(status)) {
                return Color.rgb(213, 183, 122);
            }

            if ("EXPIRADA".equals(status)) {
                return Color.rgb(230, 120, 100);
            }

            if ("ENCERRADA".equals(status)) {
                return Color.LTGRAY;
            }

            return Color.WHITE;
        }

        private TextView criarTexto(
                String texto,
                int tamanho,
                int cor,
                boolean negrito) {

            TextView view = new TextView(
                    ActivityHistoricoPartidas.this
            );

            view.setText(texto);
            view.setTextSize(tamanho);
            view.setTextColor(cor);

            if (negrito) {
                view.setTypeface(
                        null,
                        Typeface.BOLD
                );
            }

            return view;
        }

        class PartidaViewHolder extends RecyclerView.ViewHolder {

            LinearLayout card;

            PartidaViewHolder(View itemView) {
                super(itemView);
                card = (LinearLayout) itemView;
            }
        }
    }
}
