package com.anunciosloc.infrastructure;

import com.anunciosloc.common.exceptions.AnunciosLocException;
import com.anunciosloc.common.models.*;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;
import java.util.ArrayList;
import jakarta.jws.WebResult;
import java.util.List;

@WebService
@SOAPBinding(style = SOAPBinding.Style.RPC)
public interface InfrastructureWSInterface {

    @WebMethod
    String registarUtilizador(@WebParam(name = "email") String email,
                              @WebParam(name = "saldo") int saldo,
                              @WebParam(name = "senhaHash") String senhaHash) throws AnunciosLocException;

    @WebMethod
    InfraestruturaInfo obterInfoInfraestrutura();

    @WebMethod
    void criarLocal(@WebParam(name = "local") Local local) throws AnunciosLocException;

    @WebMethod
    @WebResult(name = "locais")
    Local[] listarLocais();

    @WebMethod
    int contarMensagens();

    @WebMethod
    void definirRestricao(@WebParam(name = "localNome") String localNome,
                          @WebParam(name = "regras") ArrayList<String> regras) throws AnunciosLocException;

    @WebMethod
    int obterSaldo(@WebParam(name = "email") String email);

    @WebMethod
    SaldoReplica lerSaldo(@WebParam(name = "email") String email);

    @WebMethod
    void escreverSaldo(@WebParam(name = "email") String email,
                       @WebParam(name = "valor") int valor,
                       @WebParam(name = "versao") long versao);

    @WebMethod
    void postarMensagem(@WebParam(name = "conteudo") String conteudo,
                        @WebParam(name = "autorEmail") String autorEmail,
                        @WebParam(name = "localNome") String localNome,
                        @WebParam(name = "pontosPremio") int pontosPremio) throws AnunciosLocException;

    @WebMethod
    Mensagem[] receberMensagens(@WebParam(name = "email") String email,
                                @WebParam(name = "localNome") String localNome) throws AnunciosLocException;

    @WebMethod
    String ping();

    @WebMethod
    String conectarUtilizador(@WebParam(name = "email") String email);

    @WebMethod
    String desconectarUtilizador(@WebParam(name = "email") String email);

    @WebMethod
    void clear();

    @WebMethod
    Mensagem[] listarTodasMensagens();
}