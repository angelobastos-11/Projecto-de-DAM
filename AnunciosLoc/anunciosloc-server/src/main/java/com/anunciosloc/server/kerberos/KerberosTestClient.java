package com.anunciosloc.server.kerberos;

import com.anunciosloc.server.AnunciosLocWSInterface;
import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.Service;
import javax.xml.namespace.QName;
import java.net.URL;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class KerberosTestClient {
    public static void main(String[] args) throws Exception {
        // Contactar AS
        URL asWsdl = new URL("http://localhost:8090/kerberos?wsdl");
        QName asServiceName = new QName("http://kerberos.server.anunciosloc.com/", "KerberosASImplService");
        Service asService = Service.create(asWsdl, asServiceName);
        KerberosAS as = asService.getPort(KerberosAS.class);
        String resposta = as.obterTicket("alice", "123", "AnunciosLocServer");
        String[] parts = resposta.split("\\|");
        byte[] sessionKey = Base64.getDecoder().decode(parts[0]);
        byte[] ticket = Base64.getDecoder().decode(parts[1]);

        // Cliente do servidor central
        URL centralWsdl = new URL("http://localhost:8086/anunciosloc?wsdl");
        QName centralServiceName = new QName("http://server.anunciosloc.com/", "AnunciosLocWSService");
        Service centralService = Service.create(centralWsdl, centralServiceName);
        AnunciosLocWSInterface port = centralService.getPort(AnunciosLocWSInterface.class);

        // Adicionar handler
        BindingProvider bp = (BindingProvider) port;
        List<jakarta.xml.ws.handler.Handler> handlerChain = new ArrayList<>();
        handlerChain.add(new KerberosClientHandler(sessionKey, ticket, "alice"));
        bp.getBinding().setHandlerChain(handlerChain);

        // Invocar
        String result = port.ativarUtilizador("ana@email.com","123");
        System.out.println("Resultado: " + result);
    }
}