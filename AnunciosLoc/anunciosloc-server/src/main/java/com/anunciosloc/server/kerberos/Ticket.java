package com.anunciosloc.server.kerberos;

import java.io.Serializable;
import java.util.Date;

public class Ticket implements Serializable {
    private String sessionKeyBase64;  // chave de sessão (base64)
    private String clientName;
    private Date expiration;

    public Ticket() {}

    public Ticket(String sessionKeyBase64, String clientName, Date expiration) {
        this.sessionKeyBase64 = sessionKeyBase64;
        this.clientName = clientName;
        this.expiration = expiration;
    }

    // --- Getters e Setters ---

    public String getSessionKeyBase64() {
        return sessionKeyBase64;
    }

    public void setSessionKeyBase64(String sessionKeyBase64) {
        this.sessionKeyBase64 = sessionKeyBase64;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public Date getExpiration() {
        return expiration;
    }

    public void setExpiration(Date expiration) {
        this.expiration = expiration;
    }
}