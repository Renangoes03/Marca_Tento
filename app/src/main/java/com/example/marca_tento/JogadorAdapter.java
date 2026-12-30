
package com.example.marca_tento;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.marca_tento.model.Jogador;

import java.util.List;

public class JogadorAdapter extends RecyclerView.Adapter<JogadorAdapter.JogadorViewHolder> {

    private final List<Jogador> jogadores;
    private final OnJogadorClickListener listener;

    public interface OnJogadorClickListener {
        void onJogadorClick(Jogador jogador);
    }

    public JogadorAdapter(
            List<Jogador> jogadores,
            OnJogadorClickListener listener) {

        this.jogadores = jogadores;
        this.listener = listener;
    }

    @NonNull
    @Override
    public JogadorViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_jogador, parent, false);

        return new JogadorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull JogadorViewHolder holder, int position) {

        Jogador jogador = jogadores.get(position);

        String nome = jogador.getNome() == null
                ? "Jogador"
                : jogador.getNome();

        String apelido = jogador.getApelido();

        holder.txtNome.setText(
                apelido != null && !apelido.trim().isEmpty()
                        ? apelido
                        : nome
        );

        String id = jogador.getJogadorId();

        holder.txtId.setText(
                "ID: " + (id != null ? id : "Não informado")
        );

        String inicial = !nome.trim().isEmpty()
                ? nome.trim().substring(0, 1).toUpperCase()
                : "?";

        holder.txtInicial.setText(inicial);

        holder.txtPartidas.setText(
                String.valueOf(jogador.getPartidasJogadas())
        );

        holder.txtVitorias.setText(
                String.valueOf(jogador.getVitorias())
        );

        holder.txtDerrotas.setText(
                String.valueOf(jogador.getDerrotas())
        );

        boolean ativo = jogador.isAtivo();

        holder.txtStatus.setText(ativo ? "Ativo" : "Inativo");

        if (ativo) {
            holder.txtStatus.setTextColor(0xFF35D989);
            holder.txtStatus.setBackgroundResource(
                    R.drawable.bg_status_ativo
            );
        } else {
            holder.txtStatus.setTextColor(0xFFBBBBBB);
            holder.txtStatus.setBackgroundColor(0xFF333333);
        }

        // Clique no cartão do jogador
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onJogadorClick(jogador);
            }
        });
    }

    @Override
    public int getItemCount() {
        return jogadores.size();
    }

    static class JogadorViewHolder extends RecyclerView.ViewHolder {

        TextView txtInicial;
        TextView txtNome;
        TextView txtId;
        TextView txtStatus;
        TextView txtPartidas;
        TextView txtVitorias;
        TextView txtDerrotas;

        public JogadorViewHolder(@NonNull View itemView) {
            super(itemView);

            txtInicial = itemView.findViewById(R.id.txtInicialJogador);
            txtNome = itemView.findViewById(R.id.txtNomeJogador);
            txtId = itemView.findViewById(R.id.txtIdJogador);
            txtStatus = itemView.findViewById(R.id.txtStatusJogador);
            txtPartidas = itemView.findViewById(R.id.txtPartidas);
            txtVitorias = itemView.findViewById(R.id.txtVitorias);
            txtDerrotas = itemView.findViewById(R.id.txtDerrotas);
        }
    }
}
