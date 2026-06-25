package com.anunciosloc.infrastructure;

import java.io.Serializable;

public class SaldoReplica implements Serializable {
    private String email;
    private int valor;
    private long versao;

    public SaldoReplica() {}

    public SaldoReplica(String email, int valor, long versao) {
        this.email = email;
        this.valor = valor;
        this.versao = versao;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getValor() { return valor; }
    public void setValor(int valor) { this.valor = valor; }
    public long getVersao() { return versao; }
    public void setVersao(long versao) { this.versao = versao; }
}