package com.anunciosloc.infrastructure;

import jakarta.xml.ws.Service;
import java.net.URL;

public class TestClient {
    public static void main(String[] args) throws Exception {
        // Testar Infra1
        URL url1 = new URL("http://localhost:8080/infrastructure?wsdl");
        Service service1 = Service.create(url1,
                new javax.xml.namespace.QName("http://infrastructure.anunciosloc.com/", "InfrastructureWSService"));
        InfrastructureWSInterface client1 = service1.getPort(InfrastructureWSInterface.class);
        System.out.println("Infra1: " + client1.ping());

        // Testar Infra2
        URL url2 = new URL("http://localhost:8082/infrastructure?wsdl");
        Service service2 = Service.create(url2,
                new javax.xml.namespace.QName("http://infrastructure.anunciosloc.com/", "InfrastructureWSService"));
        InfrastructureWSInterface client2 = service2.getPort(InfrastructureWSInterface.class);
        System.out.println("Infra2: " + client2.ping());

        // Testar Infra3
        URL url3 = new URL("http://localhost:8084/infrastructure?wsdl");
        Service service3 = Service.create(url3,
                new javax.xml.namespace.QName("http://infrastructure.anunciosloc.com/", "InfrastructureWSService"));
        InfrastructureWSInterface client3 = service3.getPort(InfrastructureWSInterface.class);
        System.out.println("Infra3: " + client3.ping());
    }
}