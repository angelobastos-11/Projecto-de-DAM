package com.anunciosloc.server.kerberos;

public class KerberosConstants {
    public static final String AS_SERVICE_URL = "http://localhost:8090/kerberos";
    public static final String SERVER_NAME = "AnunciosLocServer";
    public static final String SALT = "AnunciosLocSalt";
    public static final String ENCRYPTION_ALGORITHM = "AES/GCM/NoPadding";
    public static final int AES_KEY_SIZE = 256;
    public static final String MAC_ALGORITHM = "HmacSHA256";
    public static final long TICKET_LIFETIME_MS = 8 * 3600 * 1000; // 8 horas
}