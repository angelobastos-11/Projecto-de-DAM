package com.anunciosloc.server;

import com.anunciosloc.common.models.*;
import com.anunciosloc.infrastructure.InfrastructureWSInterface;
import com.anunciosloc.infrastructure.SaldoReplica;
import jakarta.xml.ws.Service;
import javax.xml.namespace.QName;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InfrastructureClient {
    private final String id;
    private final InfrastructureWSInterface port;

    // Mapa de URLs para IDs (ou pode extrair da própria URL)
    private static final Map<String, String> URL_TO_ID = new HashMap<>();
    static {
        URL_TO_ID.put("http://localhost:8081/infrastructure?wsdl", "infraCC1");
        URL_TO_ID.put("http://localhost:8083/infrastructure?wsdl", "infraCC2");
        URL_TO_ID.put("http://localhost:8085/infrastructure?wsdl", "infraCC3");
    }

    public InfrastructureClient(String url) throws Exception {
        this.id = URL_TO_ID.get(url);
        if (this.id == null) {
            throw new IllegalArgumentException("URL desconhecida: " + url);
        }
        URL wsdlUrl = new URL(url);
        QName serviceName = new QName("http://infrastructure.anunciosloc.com/", "InfrastructureWSService");
        Service service = Service.create(wsdlUrl, serviceName);
        port = service.getPort(InfrastructureWSInterface.class);
    }

    public String getId() { return id; }

    public String ping() { return port.ping(); }
    public InfraestruturaInfo obterInfoInfraestrutura() { return port.obterInfoInfraestrutura(); }
    public void criarLocal(Local local) throws Exception { port.criarLocal(local); }
    public void definirRestricao(String localNome, ArrayList<String> regras) throws Exception { port.definirRestricao(localNome, regras); }
    public int obterSaldo(String email) { return port.obterSaldo(email); }
    public SaldoReplica lerSaldo(String email) { return port.lerSaldo(email); }
    public void escreverSaldo(String email, int valor, long versao) { port.escreverSaldo(email, valor, versao); }
    public void postarMensagem(String conteudo, String autorEmail, String localNome, int pontosPremio) throws Exception {
        port.postarMensagem(conteudo, autorEmail, localNome, pontosPremio);
    }

    public List<Mensagem> receberMensagens(String email, String localNome) throws Exception {
        Mensagem[] arr = port.receberMensagens(email, localNome);
        return arr != null ? Arrays.asList(arr) : new ArrayList<>();
    }

    public Local[] listarLocais() {
        return port.listarLocais();
    }
    public Mensagem[] listarTodasMensagens() {
        return port.listarTodasMensagens();
    }
    /*public void conectarUtilizador(String email) { port.conectarUtilizador(email); }
    public void desconectarUtilizador(String email) { port.desconectarUtilizador(email); }*/
    public void clear() { port.clear(); }

    public String conectarUtilizador(String email) {
        return port.conectarUtilizador(email);
    }

    public String desconectarUtilizador(String email) {
        return port.desconectarUtilizador(email);
    }
}