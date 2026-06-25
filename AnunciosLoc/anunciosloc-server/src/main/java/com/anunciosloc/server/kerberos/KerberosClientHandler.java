package com.anunciosloc.server.kerberos;

import jakarta.xml.soap.SOAPElement;
import jakarta.xml.soap.SOAPEnvelope;
import jakarta.xml.soap.SOAPHeader;
import jakarta.xml.soap.SOAPMessage;
import jakarta.xml.ws.handler.MessageContext;
import jakarta.xml.ws.handler.soap.SOAPHandler;
import jakarta.xml.ws.handler.soap.SOAPMessageContext;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.namespace.QName;
import java.io.ByteArrayOutputStream;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Collections;
import java.util.Set;

public class KerberosClientHandler implements SOAPHandler<SOAPMessageContext> {
    private final byte[] sessionKey;
    private final byte[] ticket;
    private final String clientName;

    public KerberosClientHandler(byte[] sessionKey, byte[] ticket, String clientName) {
        this.sessionKey = sessionKey;
        this.ticket = ticket;
        this.clientName = clientName;
    }

    @Override
    public boolean handleMessage(SOAPMessageContext context) {
        Boolean outbound = (Boolean) context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY);
        if (outbound) {
            try {
                SOAPMessage message = context.getMessage();
                SOAPEnvelope envelope = message.getSOAPPart().getEnvelope();
                SOAPHeader header = envelope.getHeader();
                if (header == null) header = envelope.addHeader();

                // Adicionar ticket (em base64)
                SOAPElement ticketElem = header.addChildElement("Ticket", "ns", "http://kerberos.anunciosloc.com/");
                ticketElem.addTextNode(Base64.getEncoder().encodeToString(ticket));

                // Criar autenticador (timestamp + clientName) e MAC
                long timestamp = System.currentTimeMillis();
                String authenticatorPlain = clientName + "|" + timestamp;
                Mac mac = Mac.getInstance("HmacSHA256");
                mac.init(new SecretKeySpec(sessionKey, "HmacSHA256"));
                byte[] macBytes = mac.doFinal(authenticatorPlain.getBytes());
                String authenticatorEncoded = authenticatorPlain + "|" + Base64.getEncoder().encodeToString(macBytes);

                SOAPElement authElem = header.addChildElement("Authenticator", "ns", "http://kerberos.anunciosloc.com/");
                authElem.addTextNode(authenticatorEncoded);

                message.saveChanges();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return true;
    }

    @Override
    public boolean handleFault(SOAPMessageContext context) { return true; }
    @Override
    public void close(MessageContext context) {}

    @Override
    public Set<QName> getHeaders() {
        // Indica que este handler processa os headers "Ticket" e "Authenticator"
        return Collections.emptySet(); // ou retornar os QNames específicos, se necessário
    }
}