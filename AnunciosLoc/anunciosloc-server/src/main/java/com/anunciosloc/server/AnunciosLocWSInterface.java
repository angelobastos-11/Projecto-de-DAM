package com.anunciosloc.server;

import com.anunciosloc.common.exceptions.AnunciosLocException;
import com.anunciosloc.common.models.InfraestruturaInfo;
import com.anunciosloc.common.models.Mensagem;
import com.anunciosloc.common.models.Local;
import com.anunciosloc.common.models.Utilizador;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;
import java.util.*;

@WebService
@SOAPBinding(style = SOAPBinding.Style.RPC)
public interface AnunciosLocWSInterface {
    @WebMethod
    //String ativarUtilizador(@WebParam(name = "email") String email);
    String ativarUtilizador(@WebParam(name = "email") String email,
                            @WebParam(name = "senhaHash") String senhaHash);

    @WebMethod
    InfraestruturaInfo[] listarInfraestruturas(@WebParam(name = "lat") double lat,
                                               @WebParam(name = "lon") double lon,
                                               @WebParam(name = "k") int k) throws Exception;

    @WebMethod
    void postarMensagem(@WebParam(name = "email") String email,
                        @WebParam(name = "localNome") String localNome,
                        @WebParam(name = "conteudo") String conteudo) throws Exception;

    @WebMethod
    Mensagem[] receberMensagem(@WebParam(name = "email") String email,
                               @WebParam(name = "localNome") String localNome) throws Exception;
    @WebMethod
    String ping();

    @WebMethod
    int consultarSaldo(@WebParam(name = "email") String email) throws Exception;

    @WebMethod
    void criarLocal(@WebParam(name = "local") Local local) throws AnunciosLocException;

    @WebMethod
    Local[] listarLocais(@WebParam(name = "infraId") String infraId) throws AnunciosLocException;


    @WebMethod
    String listarUtilizadores();

    @WebMethod
    String obterInfoInfraestrutura(@WebParam(name = "infraId") String infraId) throws AnunciosLocException;

    @WebMethod
    void clearAll();

    @WebMethod
    String estatisticasCompletas();

    @WebMethod
    String listarTodasMensagens();   
	
	@WebMethod
	String listarTodosLocais();

    @WebMethod
    String conectarUtilizador(@WebParam(name = "email") String email,
                              @WebParam(name = "infraId") String infraId);

    @WebMethod
    String desconectarUtilizador(@WebParam(name = "email") String email,
                                 @WebParam(name = "infraId") String infraId);

}