package com.anunciosloc.tests;

import jakarta.xml.ws.Service;
import java.net.URL;
import javax.xml.namespace.QName;
import com.anunciosloc.infrastructure.InfrastructureWS;

public class TestClient {
    public static void main(String[] args) throws Exception {
        // Namespace padrão do JAX-WS (package do servidor invertido)
        String namespace = "http://infrastructure.anunciosloc.com/";

        // Nomes padrão gerados pelo JAX-WS baseados na tua classe concreta
        String serviceName = "InfrastructureWSImplService";
        String portName = "InfrastructureWSImplPort";

        // Testar Infra1
        URL url1 = new URL("http://localhost:8080/infrastructure?wsdl");
        QName serviceQName1 = new QName(namespace, serviceName);
        Service service1 = Service.create(url1, serviceQName1);
        InfrastructureWS client1 = service1.getPort(new QName(namespace, portName), InfrastructureWS.class);
        System.out.println("Infra1: " + client1.ping());

        // Testar Infra2
        URL url2 = new URL("http://localhost:8082/infrastructure?wsdl");
        Service service2 = Service.create(url2, serviceQName1);
        InfrastructureWS client2 = service2.getPort(new QName(namespace, portName), InfrastructureWS.class);
        System.out.println("Infra2: " + client2.ping());

        // Testar Infra3
        URL url3 = new URL("http://localhost:8084/infrastructure?wsdl");
        Service service3 = Service.create(url3, serviceQName1);
        InfrastructureWS client3 = service3.getPort(new QName(namespace, portName), InfrastructureWS.class);
        System.out.println("Infra3: " + client3.ping());
    }
}