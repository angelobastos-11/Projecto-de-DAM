package com.anunciosloc.server.kerberos;

import jakarta.jws.WebMethod;
import jakarta.jws.WebService;

@WebService
public interface KerberosAS {
    @WebMethod
    String obterTicket(String username, String password, String serviceName) throws Exception;
}