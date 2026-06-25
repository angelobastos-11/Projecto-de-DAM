package com.anunciosloc.server.kerberos;

import jakarta.xml.soap.SOAPHeader;
import jakarta.xml.soap.SOAPMessage;
import jakarta.xml.ws.handler.MessageContext;
import jakarta.xml.ws.handler.soap.SOAPHandler;
import jakarta.xml.ws.handler.soap.SOAPMessageContext;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.namespace.QName;
import java.util.Base64;
import java.util.Collections;
import java.util.Set;

public class KerberosServerHandler implements SOAPHandler<SOAPMessageContext> {

    private static final byte[] SERVER_SECRET = "segredo_do_servidor".getBytes();
    private static final long TIME_WINDOW_MS = 5 * 60 * 1000;

    @Override
    public boolean handleMessage(SOAPMessageContext context) {
        Boolean outbound = (Boolean) context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY);
        if (outbound) return true;

        try {
            SOAPMessage message = context.getMessage();
            SOAPHeader header = message.getSOAPHeader();
            if (header == null) throw new SecurityException("Cabeçalho SOAP vazio");

            var elements = header.getChildElements();
            if (!elements.hasNext()) throw new SecurityException("Ticket não encontrado");
            String ticketB64 = elements.next().getTextContent();
            byte[] ticketData = Base64.getDecoder().decode(ticketB64);

            if (!elements.hasNext()) throw new SecurityException("Authenticator não encontrado");
            String authStr = elements.next().getTextContent();

            // --- Ticket (em claro) ---
            String ticketPlain = new String(ticketData);
            String[] ticketParts = ticketPlain.split("\\|");
            if (ticketParts.length != 3) throw new SecurityException("Ticket malformado");
            String sessionKeyB64 = ticketParts[0];
            String clientName = ticketParts[1];
            long expiration = Long.parseLong(ticketParts[2]);

            if (System.currentTimeMillis() > expiration) throw new SecurityException("Ticket expirado");
            byte[] sessionKey = Base64.getDecoder().decode(sessionKeyB64);

            // --- Authenticator ---
            String[] authParts = authStr.split("\\|");
            if (authParts.length != 3) throw new SecurityException("Authenticator malformado");
            String clientNameAuth = authParts[0];
            long timestamp = Long.parseLong(authParts[1]);
            String macB64 = authParts[2];

            if (!clientName.equals(clientNameAuth)) {
                throw new SecurityException("Nome do cliente não coincide com o ticket");
            }
            if (Math.abs(System.currentTimeMillis() - timestamp) > TIME_WINDOW_MS) {
                throw new SecurityException("Timestamp fora da janela de validade");
            }

            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(sessionKey, "HmacSHA256"));
            String authPlain = clientNameAuth + "|" + timestamp;
            byte[] expectedMac = mac.doFinal(authPlain.getBytes());
            String expectedMacB64 = Base64.getEncoder().encodeToString(expectedMac);

            if (!macB64.equals(expectedMacB64)) {
                throw new SecurityException("MAC inválido");
            }

            // Opcional: guardar o utilizador autenticado no contexto da mensagem
            context.put("kerberos.user", clientName);
            System.out.println("🔐 Autenticação Kerberos bem-sucedida para: " + clientName);
            return true;

        } catch (Exception e) {
            throw new SecurityException("Falha na autenticação Kerberos: " + e.getMessage(), e);
        }
    }

    @Override public boolean handleFault(SOAPMessageContext context) { return true; }
    @Override public void close(MessageContext context) {}
    @Override public Set<QName> getHeaders() { return Collections.emptySet(); }
}