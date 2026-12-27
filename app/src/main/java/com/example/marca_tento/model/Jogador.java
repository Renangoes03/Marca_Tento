package com.example.marca_tento.model;

public class Jogador {

    private String nome;
    private Carta carta;
    private boolean selecionado;

    public Jogador(String nome) {
        this.nome = nome;
        this.selecionado = false;
    }

    public String getNome() {
        return nome;
    }

    public Carta getCarta() {
        return carta;
    }

    public void setCarta(Carta carta) {
        this.carta = carta;
    }

    public boolean isSelecionado() {
        return selecionado;
    }

    public void setSelecionado(boolean selecionado) {
        this.selecionado = selecionado;
    }
}
