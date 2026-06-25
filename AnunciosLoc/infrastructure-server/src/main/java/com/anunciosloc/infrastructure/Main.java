package com.anunciosloc.infrastructure;

import com.anunciosloc.common.models.Coordenadas;

public class Main {
    public static void main(String[] args) {
        // Criar uma infraestrutura de teste
        Coordenadas coords = new Coordenadas(-8.8383, 13.2344);
        InfrastructureWS ws = new InfrastructureWS("teste1", "Teste", coords, 100, 5);

        System.out.println("Infraestrutura criada: " + ws.ping());
    }
}