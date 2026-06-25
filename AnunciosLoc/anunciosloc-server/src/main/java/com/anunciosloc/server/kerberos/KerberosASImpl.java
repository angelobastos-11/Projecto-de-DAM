package com.anunciosloc.server.kerberos;

import jakarta.jws.WebService;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Random;

@WebService(endpointInterface = "com.anunciosloc.server.kerberos.KerberosAS")
public class KerberosASImpl implements KerberosAS {
    private static final byte[] SERVER_SECRET = "segredo_do_servidor".getBytes();

    @Override
    public String obterTicket(String username, String password, String serviceName) throws Exception {
        // Derivar chave do user (ex: SHA256(senha + salt))
        byte[] userKey = MessageDigest.getInstance("SHA-256").digest((password + "AnunciosLocSalt").getBytes());
        // Gerar chave de sessão aleatória (32 bytes)
        byte[] sessionKey = new byte[32];
        new Random().nextBytes(sessionKey);
        // Construir ticket: {sessionKey, username, expiracao} em claro (simplificado)
        long expiration = System.currentTimeMillis() + 3600000;
        String ticketPlain = Base64.getEncoder().encodeToString(sessionKey) + "|" + username + "|" + expiration;
        // Resposta: sessionKey (Base64) + "|" + ticketPlain (Base64)
        String response = Base64.getEncoder().encodeToString(sessionKey) + "|" + Base64.getEncoder().encodeToString(ticketPlain.getBytes());
        return response;
    }
}