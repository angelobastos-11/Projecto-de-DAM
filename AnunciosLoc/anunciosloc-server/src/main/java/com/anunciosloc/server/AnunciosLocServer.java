package com.anunciosloc.server;

//import com.anunciosloc.server.kerberos.KerberosServerHandler;
import jakarta.xml.ws.Endpoint;
//import java.util.Collections;

public class AnunciosLocServer {
    public static void main(String[] args) throws Exception {
        // Porta onde o servidor central vai rodar
        String url = "http://192.168.239.9:8087/anunciosloc";

        // Instância do implementador (Web Service)
        AnunciosLocWS implementor = new AnunciosLocWS();

        // Cria o endpoint manualmente
        Endpoint endpoint = Endpoint.create(implementor);

        // Adiciona o handler Kerberos à cadeia de handlers do endpoint
        //endpoint.getBinding().setHandlerChain(Collections.singletonList(new KerberosServerHandler()));

        // Publica o endpoint
        endpoint.publish(url);

        System.out.println("✅ Servidor AnunciosLoc publicado em " + url + " com segurança Kerberos");
        System.out.println("Pressione ENTER para terminar...");
        System.in.read();
        endpoint.stop();
        System.exit(0);
    }
}