package com.example.marca_tento.model;

import java.util.ArrayList;
import java.util.List;

public class Equipe {

    private String nome;
    private List<Jogador> jogadores;

    public Equipe(String nome) {
        this.nome = nome;
        jogadores = new ArrayList<Jogador>();
    }

    public void adicionarJogador(Jogador jogador) {
        jogadores.add(jogador);
    }

    public String getNome() {
        return nome;
    }

    public List<Jogador> getJogadores() {
        return jogadores;
    }
}
