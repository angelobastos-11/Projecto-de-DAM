package com.anunciosloc.common.models;

import java.io.Serializable;

public class Coordenadas implements Serializable {
    private double latitude;
    private double longitude;

    public Coordenadas() {}

    public Coordenadas(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters e Setters
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public double distancia(Coordenadas other) {
        double latDist = this.latitude - other.latitude;
        double lonDist = this.longitude - other.longitude;
        return Math.sqrt(latDist * latDist + lonDist * lonDist);
    }

    @Override
    public String toString() {
        return "(" + latitude + ", " + longitude + ")";
    }
}