package com.anunciosloc.server.kerberos;

import jakarta.xml.ws.Endpoint;

public class KerberosASServer {
    public static void main(String[] args) {
        String url = KerberosConstants.AS_SERVICE_URL;
        Endpoint.publish(url, new KerberosASImpl());
        System.out.println("Kerberos AS publicado em " + url);
        System.out.println("Pressione ENTER para parar...");
        try {
            System.in.read();
        } catch (Exception e) {}
        System.exit(0);
    }
}