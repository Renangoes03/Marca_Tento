package com.example.marca_tento.model;

public class Carta {

    private String valor;
    private String naipe;

    public Carta(String valor, String naipe) {
        this.valor = valor;
        this.naipe = naipe;
    }

    public String getValor() {
        return valor;
    }

    public String getNaipe() {
        return naipe;
    }

    public boolean ehRei() {
        return valor.equals("K");
    }

    @Override
    public String toString() {
        return valor + " de " + naipe;
    }
}
