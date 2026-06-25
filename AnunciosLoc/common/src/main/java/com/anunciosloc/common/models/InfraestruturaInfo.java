package com.anunciosloc.common.models;

import java.io.Serializable;

public class InfraestruturaInfo implements Serializable {
    private String id;
    private String nome;
    private Coordenadas coordenadas;
    private int capacidade;      // número máximo de utilizadores
    private int conexoesAtuais;
    private int totalAnuncios;
    private int totalEntregas;
    private int premioEntrega;   // bónus de pontos

    public InfraestruturaInfo() {}

    // Construtor para criação básica
    public InfraestruturaInfo(String id, String nome, Coordenadas coordenadas, int capacidade, int premioEntrega) {
        this.id = id;
        this.nome = nome;
        this.coordenadas = coordenadas;
        this.capacidade = capacidade;
        this.premioEntrega = premioEntrega;
        this.conexoesAtuais = 0;
        this.totalAnuncios = 0;
        this.totalEntregas = 0;
    }

    // Getters e Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Coordenadas getCoordenadas() { return coordenadas; }
    public void setCoordenadas(Coordenadas coordenadas) { this.coordenadas = coordenadas; }
    public int getCapacidade() { return capacidade; }
    public void setCapacidade(int capacidade) { this.capacidade = capacidade; }
    public int getConexoesAtuais() { return conexoesAtuais; }
    public void setConexoesAtuais(int conexoesAtuais) { this.conexoesAtuais = conexoesAtuais; }
    public int getTotalAnuncios() { return totalAnuncios; }
    public void setTotalAnuncios(int totalAnuncios) { this.totalAnuncios = totalAnuncios; }
    public int getTotalEntregas() { return totalEntregas; }
    public void setTotalEntregas(int totalEntregas) { this.totalEntregas = totalEntregas; }
    public int getPremioEntrega() { return premioEntrega; }
    public void setPremioEntrega(int premioEntrega) { this.premioEntrega = premioEntrega; }

    public int getConexoesDisponiveis() {
        return capacidade - conexoesAtuais;
    }
}