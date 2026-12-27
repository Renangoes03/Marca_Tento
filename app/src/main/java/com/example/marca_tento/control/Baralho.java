package com.example.marca_tento.control;

import com.example.marca_tento.model.Carta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Baralho {

    private List<Carta> cartas;

    public Baralho() {
        cartas = new ArrayList<Carta>();
        criarBaralho();
    }

    private void criarBaralho() {

        String[] naipes = {
                "Copas", "Ouros", "Paus", "Espadas"
        };

        String[] valores = {
                "A", "2", "3", "4", "5",
                "6", "7", "Q", "J", "K"
        };

        for (String naipe : naipes) {

            for (String valor : valores) {

                cartas.add(new Carta(valor, naipe));
            }
        }
    }

    public void embaralhar() {
        Collections.shuffle(cartas);
    }

    public Carta retirarCarta() {

        if (cartas.isEmpty()) {
            return null;
        }

        return cartas.remove(0);
    }

    public boolean acabou() {
        return cartas.isEmpty();
    }

    public int quantidadeCartas() {
        return cartas.size();
    }
}

