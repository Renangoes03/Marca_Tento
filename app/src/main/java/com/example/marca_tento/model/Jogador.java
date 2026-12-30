
package com.example.marca_tento.model;

import com.google.firebase.Timestamp;

public class Jogador {

    // Identificação
    private String jogadorId;
    private String nome;
    private String apelido;
    private boolean ativo;

    // Vinculação futura com uma conta Firebase
    private String uidConta;
    private String criadoPorUid;

    // Dados de cadastro
    private Timestamp criadoEm;

    // Estatísticas
    private int partidasJogadas;
    private int vitorias;
    private int derrotas;

    // Dados utilizados no Bater Reis
    private Carta carta;
    private boolean selecionado;

    // Construtor vazio exigido pelo Firestore
    public Jogador() {
        this.ativo = true;
        this.selecionado = false;
    }

    // Construtor utilizado no Bater Reis
    public Jogador(String nome) {
        this.nome = nome;
        this.selecionado = false;
        this.ativo = true;

        this.partidasJogadas = 0;
        this.vitorias = 0;
        this.derrotas = 0;
    }

    // Construtor para cadastro de jogador no Firebase
    public Jogador(String nome, String apelido, String criadoPorUid) {
        this.nome = nome;
        this.apelido = apelido;
        this.criadoPorUid = criadoPorUid;

        this.uidConta = null;
        this.selecionado = false;
        this.ativo = true;

        this.partidasJogadas = 0;
        this.vitorias = 0;
        this.derrotas = 0;
    }

    // =====================================
    // IDENTIFICAÇÃO
    // =====================================

    public String getJogadorId() {
        return jogadorId;
    }

    public void setJogadorId(String jogadorId) {
        this.jogadorId = jogadorId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getApelido() {
        return apelido;
    }

    public void setApelido(String apelido) {
        this.apelido = apelido;
    }

    // =====================================
    // STATUS DO JOGADOR
    // =====================================

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    // =====================================
    // CONTA FIREBASE
    // =====================================

    public String getUidConta() {
        return uidConta;
    }

    public void setUidConta(String uidConta) {
        this.uidConta = uidConta;
    }

    public String getCriadoPorUid() {
        return criadoPorUid;
    }

    public void setCriadoPorUid(String criadoPorUid) {
        this.criadoPorUid = criadoPorUid;
    }

    // =====================================
    // DATA DE CADASTRO
    // =====================================

    public Timestamp getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(Timestamp criadoEm) {
        this.criadoEm = criadoEm;
    }

    // =====================================
    // ESTATÍSTICAS
    // =====================================

    public int getPartidasJogadas() {
        return partidasJogadas;
    }

    public void setPartidasJogadas(int partidasJogadas) {
        this.partidasJogadas = partidasJogadas;
    }

    public int getVitorias() {
        return vitorias;
    }

    public void setVitorias(int vitorias) {
        this.vitorias = vitorias;
    }

    public int getDerrotas() {
        return derrotas;
    }

    public void setDerrotas(int derrotas) {
        this.derrotas = derrotas;
    }

    // =====================================
    // CARTA - BATER REIS
    // =====================================

    public Carta getCarta() {
        return carta;
    }

    public void setCarta(Carta carta) {
        this.carta = carta;
    }

    // =====================================
    // SELEÇÃO - BATER REIS
    // =====================================

    public boolean isSelecionado() {
        return selecionado;
    }

    public void setSelecionado(boolean selecionado) {
        this.selecionado = selecionado;
    }
}
