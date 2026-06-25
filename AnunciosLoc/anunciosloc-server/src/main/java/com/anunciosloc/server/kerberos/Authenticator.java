package com.anunciosloc.server.kerberos;

import java.io.Serializable;
import java.util.Date;

public class Authenticator implements Serializable {
    private String clientName;
    private Date timestamp;

    public Authenticator() {}

    public Authenticator(String clientName, Date timestamp) {
        this.clientName = clientName;
        this.timestamp = timestamp;
    }

    // --- Getters e Setters ---

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
}