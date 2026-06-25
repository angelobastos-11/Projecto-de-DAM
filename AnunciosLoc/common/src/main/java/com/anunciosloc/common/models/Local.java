package com.anunciosloc.common.models;

import java.io.Serializable;
import java.util.List;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

@XmlRootElement
@XmlType(propOrder = {"nome", "coordenadas", "infraestruturaId", "wifiSsids"})
public class Local implements Serializable {
    private String nome;
    private Coordenadas coordenadas;
    private List<String> wifiSsids; // IDs WiFi alternativos
    private String infraestruturaId;

    public Local() {}

    public Local(String nome, Coordenadas coordenadas, String infraestruturaId) {
        this.nome = nome;
        this.coordenadas = coordenadas;
        this.infraestruturaId = infraestruturaId;
    }

    // Getters e Setters
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Coordenadas getCoordenadas() { return coordenadas; }
    public void setCoordenadas(Coordenadas coordenadas) { this.coordenadas = coordenadas; }
    public List<String> getWifiSsids() { return wifiSsids; }
    public void setWifiSsids(List<String> wifiSsids) { this.wifiSsids = wifiSsids; }
    public String getInfraestruturaId() { return infraestruturaId; }
    public void setInfraestruturaId(String infraestruturaId) { this.infraestruturaId = infraestruturaId; }
}