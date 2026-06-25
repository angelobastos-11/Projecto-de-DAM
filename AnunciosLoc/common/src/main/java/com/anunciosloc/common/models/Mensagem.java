package com.anunciosloc.common.models;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

public class Mensagem implements Serializable {
    private String id;
    private String conteudo;
    private String autorEmail;
    private String localNome;
    private Date dataPublicacao;
    private int pontosPremio;

    public Mensagem() {
        this.id = UUID.randomUUID().toString();
        this.dataPublicacao = new Date();
    }

    public Mensagem(String conteudo, String autorEmail, String localNome, int pontosPremio) {
        this();
        this.conteudo = conteudo;
        this.autorEmail = autorEmail;
        this.localNome = localNome;
        this.pontosPremio = pontosPremio;
    }

    // Getters e Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getConteudo() { return conteudo; }
    public void setConteudo(String conteudo) { this.conteudo = conteudo; }
    public String getAutorEmail() { return autorEmail; }
    public void setAutorEmail(String autorEmail) { this.autorEmail = autorEmail; }
    public String getLocalNome() { return localNome; }
    public void setLocalNome(String localNome) { this.localNome = localNome; }
    public Date getDataPublicacao() { return dataPublicacao; }
    public void setDataPublicacao(Date dataPublicacao) { this.dataPublicacao = dataPublicacao; }
    public int getPontosPremio() { return pontosPremio; }
    public void setPontosPremio(int pontosPremio) { this.pontosPremio = pontosPremio; }
}