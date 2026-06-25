package com.anunciosloc.server;

import com.anunciosloc.common.exceptions.AnunciosLocException;
import com.anunciosloc.common.models.*;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import com.anunciosloc.infrastructure.SaldoReplica;
import java.security.MessageDigest;


@WebService(endpointInterface = "com.anunciosloc.server.AnunciosLocWSInterface")
@SOAPBinding(style = SOAPBinding.Style.RPC)
public class AnunciosLocWS implements AnunciosLocWSInterface {

    // Lista fixa de URLs das infraestruturas (depois virá do UDDI)
    private final List<InfrastructureClient> infraClients = new ArrayList<>();
    private final Map<String, Utilizador> utilizadores = new ConcurrentHashMap<>(); // estado do servidor central
    private final QuorumManager quorumManager;

    private final Map<String, InfrastructureClient> clientMap = new HashMap<>();

    public AnunciosLocWS() throws Exception {
        String[] urls = {
                "http://localhost:8081/infrastructure?wsdl",
                "http://localhost:8083/infrastructure?wsdl",
                "http://localhost:8085/infrastructure?wsdl"
        };
        String[] ids = {"infraCC1", "infraCC2", "infraCC3"};

        for (int i = 0; i < urls.length; i++) {
            try {
                InfrastructureClient client = new InfrastructureClient(urls[i]);
                infraClients.add(client);
                clientMap.put(ids[i], client);
                System.out.println("Cliente criado para " + ids[i] + " em " + urls[i]);
            } catch (Exception e) {
                System.err.println("Erro ao criar cliente para " + urls[i] + ": " + e.getMessage());
            }
        }

        if (infraClients.size() != 3) {
            throw new RuntimeException("Apenas " + infraClients.size() + " infraestruturas disponíveis.");
        }

        this.quorumManager = new QuorumManager(infraClients);
    }

    /*@WebMethod
    public String ativarUtilizador(@WebParam(name = "email") String email) {
        if (email == null || email.trim().isEmpty())
            return "Email inválido";
        if (utilizadores.containsKey(email))
            return "Utilizador já activado";
        utilizadores.put(email, new Utilizador(email, 10));
        return "Utilizador " + email + " activado com sucesso (saldo inicial 10)";
    }*/

    @Override
    public String ativarUtilizador(String email, String senha) {
        if (email == null || email.trim().isEmpty()) {
            return "E-mail inválido";
        }
        if (utilizadores.containsKey(email)) {
            return "Utilizador já activado";
        }
        // Calcula o hash da senha (SHA-256)
        String senhaHash;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(senha.getBytes("UTF-8"));
            senhaHash = Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            senhaHash = "erro";
        }
        Utilizador u = new Utilizador(email, 10);
        u.setSenhaHash(senhaHash);
        utilizadores.put(email, u);
        return "Utilizador " + email + " activado com sucesso (saldo inicial 10)";
    }

    @WebMethod
    public InfraestruturaInfo[] listarInfraestruturas(@WebParam(name = "lat") double lat,
                                                      @WebParam(name = "lon") double lon,
                                                      @WebParam(name = "k") int k) throws Exception {
        List<InfraestruturaInfo> list = new ArrayList<>();
        for (InfrastructureClient client : infraClients) {
            list.add(client.obterInfoInfraestrutura());
        }
        // Ordenar por distância (usando as coordenadas da infra)
        Coordenadas origem = new Coordenadas(lat, lon);
        list.sort(Comparator.comparingDouble(info -> info.getCoordenadas().distancia(origem)));
        List<InfraestruturaInfo> result = k > list.size() ? list : list.subList(0, k);
        return result.toArray(new InfraestruturaInfo[0]);  // converter para array
    }

    @WebMethod
    public void postarMensagem(@WebParam(name = "email") String email,
                               @WebParam(name = "localNome") String localNome,
                               @WebParam(name = "conteudo") String conteudo) throws Exception {
        // Validar utilizador activo
        if (!utilizadores.containsKey(email))
            throw new AnunciosLocException("Utilizador não ativado: " + email);

        // Escolher infraestrutura que contém o local (simplificado: percorre todas)
        // Dentro de postarMensagem:
        for (InfrastructureClient client : infraClients) {
            Local[] locais = client.listarLocais();
            for (Local loc : locais) {
                if (loc.getNome().equals(localNome)) {
                    client.postarMensagem(conteudo, email, localNome, 10);
                    return;
                }
            }
        }
        throw new AnunciosLocException("Local não encontrado: " + localNome);
    }

    @WebMethod
    public Mensagem[] receberMensagem(@WebParam(name = "email") String email,
                                      @WebParam(name = "localNome") String localNome) throws Exception {
        for (InfrastructureClient client : infraClients) {
            Local[] locais = client.listarLocais();
            for (Local loc : locais) {
                if (loc.getNome().equals(localNome)) {
                    List<Mensagem> msgs = client.receberMensagens(email, localNome);
                    // Credita bónus ao autor de cada mensagem (evitar duplicados)
                    for (Mensagem msg : msgs) {
                        // Verificar se este utilizador já recebeu esta mensagem? (simplificando, vamos creditar sempre)
                        atualizarSaldo(msg.getAutorEmail(), client.obterInfoInfraestrutura().getPremioEntrega(), System.currentTimeMillis());
                    }
                    return msgs.toArray(new Mensagem[0]);
                }
            }
        }
        return new Mensagem[0];
    }

    @WebMethod
    public int consultarSaldo(@WebParam(name = "email") String email) throws Exception {
        SaldoReplica saldo = quorumManager.lerSaldo(email);
        return saldo.getValor();
    }


    private void atualizarSaldo(String email, int delta, long versaoBase) throws Exception {
        SaldoReplica atual = quorumManager.lerSaldo(email);
        int novoValor = atual.getValor() + delta;
        long novaVersao = Math.max(atual.getVersao(), versaoBase) + 1;
        quorumManager.escreverSaldo(email, novoValor, novaVersao);
    }

    // Operações administrativas (para o gestor)
    /*@WebMethod
    public void criarLocal(@WebParam(name = "local") Local local) throws Exception {
        // Escolhe a infraestrutura com base nas coordenadas? Simplificado: usa a primeira
        infraClients.get(0).criarLocal(local);
    }*/

    @Override
    public String ping() {
        return "Pong de AnunciosLocServer";
    }

    @Override
    public void criarLocal(Local local) throws AnunciosLocException {
        String infraId = local.getInfraestruturaId();
        InfrastructureClient client = clientMap.get(infraId);
        if (client == null) {
            throw new AnunciosLocException("Infraestrutura com ID " + infraId + " não encontrada.");
        }
        try {
            client.criarLocal(local);
        } catch (Exception e) {
            throw new AnunciosLocException("Erro ao criar local na infra " + infraId + ": " + e.getMessage());
        }
    }


    @Override
    public Local[] listarLocais(String infraId) throws AnunciosLocException {
        for (InfrastructureClient client : infraClients) {
            if (client.getId().equals(infraId)) {
                return client.listarLocais(); 
            }
        }
        throw new AnunciosLocException("Infra não encontrada: " + infraId);
    }

    @Override
    public String listarUtilizadores() {
        if (utilizadores.isEmpty()) {
            return "<utilizadores/>";
        }
        StringBuilder sb = new StringBuilder("<utilizadores>");
        for (Utilizador u : utilizadores.values()) {
            sb.append("<utilizador>")
                    .append("<email>").append(escapeXml(u.getEmail())).append("</email>")
                    .append("<saldo>").append(u.getSaldo()).append("</saldo>")
                    .append("<senhaHash>").append(escapeXml(u.getSenhaHash())).append("</senhaHash>")
                    .append("</utilizador>");
        }
        sb.append("</utilizadores>");
        return sb.toString();
    }

    private String escapeXml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    @Override
    public String obterInfoInfraestrutura(String infraId) throws AnunciosLocException {
        for (InfrastructureClient client : infraClients) {
            if (client.getId().equals(infraId)) {
                InfraestruturaInfo info = client.obterInfoInfraestrutura();
                StringBuilder sb = new StringBuilder("<infraInfo>");
                sb.append("<id>").append(escapeXml(info.getId())).append("</id>")
                        .append("<nome>").append(escapeXml(info.getNome())).append("</nome>")
                        .append("<totalAnuncios>").append(info.getTotalAnuncios()).append("</totalAnuncios>")
                        .append("<totalEntregas>").append(info.getTotalEntregas()).append("</totalEntregas>")
                        .append("<capacidade>").append(info.getCapacidade()).append("</capacidade>")
                        .append("<conexoesAtuais>").append(info.getConexoesAtuais()).append("</conexoesAtuais>")
                        .append("</infraInfo>");
                return sb.toString();
            }
        }
        throw new AnunciosLocException("Infra não encontrada: " + infraId);
    }

    @Override
    public void clearAll() {
        for (InfrastructureClient client : infraClients) {
            client.clear();
        }
        utilizadores.clear();
    }

    @Override
    public String estatisticasCompletas() {
        StringBuilder sb = new StringBuilder("<dados>");

        // Utilizadores ordenados por saldo (top 5)
        List<Utilizador> sorted = new ArrayList<>(utilizadores.values());
        sorted.sort((a,b) -> Integer.compare(b.getSaldo(), a.getSaldo()));
        int top = Math.min(5, sorted.size());
        sb.append("<topUtilizadores>");
        for (int i = 0; i < top; i++) {
            Utilizador u = sorted.get(i);
            sb.append("<utilizador>")
                    .append("<email>").append(escapeXml(u.getEmail())).append("</email>")
                    .append("<saldo>").append(u.getSaldo()).append("</saldo>")
                    .append("</utilizador>");
        }
        sb.append("</topUtilizadores>");

        // Infraestruturas com conexões e estatísticas
        sb.append("<infraestruturas>");
        for (InfrastructureClient client : infraClients) {
            InfraestruturaInfo info = client.obterInfoInfraestrutura();
            sb.append("<infra>")
                    .append("<id>").append(escapeXml(info.getId())).append("</id>")
                    .append("<nome>").append(escapeXml(info.getNome())).append("</nome>")
                    .append("<conexoesAtuais>").append(info.getConexoesAtuais()).append("</conexoesAtuais>")
                    .append("<totalAnuncios>").append(info.getTotalAnuncios()).append("</totalAnuncios>")
                    .append("<totalEntregas>").append(info.getTotalEntregas()).append("</totalEntregas>")
                    .append("</infra>");
        }
        sb.append("</infraestruturas>");

        // anúncios por local
        sb.append("</dados>");
        return sb.toString();
    }

    @Override
    public String listarTodasMensagens() {
        // Implementação que agrega mensagens de todas as infraestruturas
        StringBuilder sb = new StringBuilder("<mensagens>");
        for (InfrastructureClient client : infraClients) {
            try {
                // Assume que o InfrastructureClient tem um método listarTodasMensagens() que retorna Mensagem[]
                Mensagem[] msgs = client.listarTodasMensagens();
                for (Mensagem m : msgs) {
                    sb.append("<mensagem>")
                            .append("<conteudo>").append(escapeXml(m.getConteudo())).append("</conteudo>")
                            .append("<autorEmail>").append(escapeXml(m.getAutorEmail())).append("</autorEmail>")
                            .append("<localNome>").append(escapeXml(m.getLocalNome())).append("</localNome>")
                            .append("<dataPublicacao>").append(m.getDataPublicacao().getTime()).append("</dataPublicacao>")
                            .append("<pontosPremio>").append(m.getPontosPremio()).append("</pontosPremio>")
                            .append("</mensagem>");
                }
            } catch (Exception e) {
                System.err.println("Erro ao listar mensagens da infra " + client.getId() + ": " + e.getMessage());
            }
        }
        sb.append("</mensagens>");
        return sb.toString();
    }
	
	@Override
	public String listarTodosLocais() {
		StringBuilder sb = new StringBuilder("<locais>");
		for (InfrastructureClient client : infraClients) {
			Local[] locais = client.listarLocais();
			for (Local l : locais) {
				sb.append("<local>")
				  .append("<nome>").append(escapeXml(l.getNome())).append("</nome>")
				  .append("<latitude>").append(l.getCoordenadas().getLatitude()).append("</latitude>")
				  .append("<longitude>").append(l.getCoordenadas().getLongitude()).append("</longitude>")
				  .append("<infraestruturaId>").append(escapeXml(l.getInfraestruturaId())).append("</infraestruturaId>")
				  .append("</local>");
			}
		}
		sb.append("</locais>");
		return sb.toString();
	}

    @Override
    public String conectarUtilizador(String email, String infraId) {
        for (InfrastructureClient client : infraClients) {
            if (client.getId().equals(infraId)) {
                try {
                    return client.conectarUtilizador(email);
                } catch (Exception e) {
                    return "Erro ao conectar: " + e.getMessage();
                }
            }
        }
        return "Infraestrutura não encontrada: " + infraId;
    }

    @Override
    public String desconectarUtilizador(String email, String infraId) {
        for (InfrastructureClient client : infraClients) {
            if (client.getId().equals(infraId)) {
                try {
                    return client.desconectarUtilizador(email);
                } catch (Exception e) {
                    return "Erro ao desconectar: " + e.getMessage();
                }
            }
        }
        return "Infraestrutura não encontrada: " + infraId;
    }

}