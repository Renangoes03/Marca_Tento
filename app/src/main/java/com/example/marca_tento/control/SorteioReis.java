package com.example.marca_tento.control;

import com.example.marca_tento.model.Carta;
import com.example.marca_tento.model.Jogador;
import com.example.marca_tento.model.Equipe;

import java.util.ArrayList;
import java.util.List;

public class SorteioReis {

    private List<Jogador> jogadores;
    private Equipe timeA;
    private Equipe timeB;

    private Baralho baralho;

    private int tamanhoEquipe;

    public SorteioReis(int quantidade) {

        if (quantidade != 4 && quantidade != 6) {
            throw new IllegalArgumentException(
                    "Escolha 4 ou 6 jogadores."
            );
        }

        jogadores = new ArrayList<Jogador>();

        tamanhoEquipe = quantidade / 2;

        timeA = new Equipe("Time A");
        timeB = new Equipe("Time B");

        baralho = new Baralho();
    }

    public void adicionarJogador(String nome) {

        if (jogadores.size() >= tamanhoEquipe * 2) {
            throw new IllegalStateException(
                    "Quantidade máxima de jogadores atingida."
            );
        }

        jogadores.add(new Jogador(nome));
    }

    public void iniciarSorteio() {

        if (jogadores.size() != tamanhoEquipe * 2) {
            throw new IllegalStateException(
                    "Cadastre todos os jogadores primeiro."
            );
        }

        int selecionados = 0;

        while (selecionados < jogadores.size()) {

            if (baralho.acabou()) {
                baralho = new Baralho();
            }

            baralho.embaralhar();

            for (int i = 0; i < jogadores.size(); i++) {

                Jogador jogador = jogadores.get(i);

                if (!jogador.isSelecionado()) {

                    if (baralho.acabou()) {
                        break;
                    }

                    Carta carta = baralho.retirarCarta();

                    jogador.setCarta(carta);

                    if (carta.ehRei()) {

                        jogador.setSelecionado(true);

                        if (selecionados < tamanhoEquipe) {

                            timeA.adicionarJogador(jogador);

                        } else {

                            timeB.adicionarJogador(jogador);
                        }

                        selecionados++;
                    }
                }
            }
        }
    }

    public Equipe getTimeA() {
        return timeA;
    }

    public Equipe getTimeB() {
        return timeB;
    }

    public List<Jogador> getJogadores() {
        return jogadores;
    }
}

