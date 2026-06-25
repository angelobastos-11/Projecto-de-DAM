package com.anunciosloc.common.models;

import java.io.Serializable;

public class Utilizador implements Serializable {
    private String email;
    private String senhaHash; // Para Parte 3 (Kerberos)
    private int saldo;

    public Utilizador() {}

    public Utilizador(String email, int saldoInicial) {
        this.email = email;
        this.saldo = saldoInicial;
    }

    // Getters e Setters
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }
    public int getSaldo() { return saldo; }
    public void setSaldo(int saldo) { this.saldo = saldo; }

    @Override
    public String toString() {
        return "Utilizador{email='" + email + "', saldo=" + saldo + "}";
    }
}