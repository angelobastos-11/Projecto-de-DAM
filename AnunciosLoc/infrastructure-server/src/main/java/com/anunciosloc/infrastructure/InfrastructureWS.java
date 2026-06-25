package com.anunciosloc.infrastructure;

import com.anunciosloc.common.exceptions.AnunciosLocException;
import com.anunciosloc.common.models.*;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@WebService(endpointInterface = "com.anunciosloc.infrastructure.InfrastructureWSInterface")
@SOAPBinding(style = SOAPBinding.Style.RPC)
public class InfrastructureWS implements InfrastructureWSInterface {

    private final String id;
    private final String nome;
    private final Coordenadas coordenadas;
    private final int capacidade;
    private final int premioEntrega;

    private int conexoesAtuais = 0;
    private int totalAnuncios = 0;
    private int totalEntregas = 0;

    private final Map<String, Local> locais = new ConcurrentHashMap<>();
    private final Map<String, List<String>> restricoes = new ConcurrentHashMap<>();
    private final Map<String, SaldoReplica> saldos = new ConcurrentHashMap<>();
    private final List<Mensagem> mensagens = new ArrayList<>();

    public InfrastructureWS(String id, String nome, Coordenadas coordenadas, int capacidade, int premioEntrega) {
        this.id = id;
        this.nome = nome;
        this.coordenadas = coordenadas;
        this.capacidade = capacidade;
        this.premioEntrega = premioEntrega;
    }

    @Override
    public String registarUtilizador(String email, int saldo, String senhaHash) throws AnunciosLocException {
        System.out.println("[DEBUG] Email: " + email);
        System.out.println("[DEBUG] Saldo: " + saldo);

        if (email == null || email.isEmpty()) {
            throw new AnunciosLocException("Utilizador inválido - email vazio");
        }

        Utilizador utilizador = new Utilizador();
        utilizador.setEmail(email);
        utilizador.setSaldo(saldo);
        utilizador.setSenhaHash(senhaHash);

        SaldoReplica existing = saldos.get(email);
        if (existing != null) {
            return "Utilizador já registado: " + email + " (saldo actual: " + existing.getValor() + ")";
        }
        int saldoInicial = saldo > 0 ? saldo : 10;
        saldos.put(utilizador.getEmail(), new SaldoReplica(utilizador.getEmail(), saldoInicial, 0));
        System.out.println("[Infra " + nome + "] Utilizador registado: " + utilizador.getEmail());

        return "Utilizador registado com sucesso: " + utilizador.getEmail();
    }

    @Override
    public InfraestruturaInfo obterInfoInfraestrutura() {
        InfraestruturaInfo info = new InfraestruturaInfo(id, nome, coordenadas, capacidade, premioEntrega);
        info.setConexoesAtuais(conexoesAtuais);
        info.setTotalAnuncios(totalAnuncios);
        info.setTotalEntregas(totalEntregas);
        return info;
    }

    @Override
    public void criarLocal(Local local) throws AnunciosLocException {
        System.out.println("[DEBUG] criarLocal chamado - nome: " + local.getNome());

        if (locais.containsKey(local.getNome())) {
            throw new AnunciosLocException("Local já existe: " + local.getNome());
        }
        local.setInfraestruturaId(id);
        locais.put(local.getNome(), local);

        System.out.println("[DEBUG] Locais depois de adicionar: " + locais.size());
        System.out.println("[Infra " + nome + "] Local criado: " + local.getNome());
    }

    @Override
    public Local[] listarLocais() {
        System.out.println("[DEBUG] listarLocais chamado - locais: " + locais.size());
        return locais.values().toArray(new Local[0]);
    }


    @Override
    public void definirRestricao(String localNome, ArrayList<String> regras) throws AnunciosLocException {
        if (!locais.containsKey(localNome)) {
            throw new AnunciosLocException("Local não existe: " + localNome);
        }
        restricoes.put(localNome, regras);
        System.out.println("[Infra " + nome + "] Restrições definidas para " + localNome);
    }

    @Override
    public int obterSaldo(String email) {
        System.out.println("[DEBUG] obterSaldo chamado para email: '" + email + "'");
        System.out.println("[DEBUG] Conteúdo do mapa saldos: " + saldos.keySet());

        SaldoReplica saldo = saldos.get(email);
        int valor = (saldo != null) ? saldo.getValor() : 0;
        System.out.println("[DEBUG] Valor retornado: " + valor);
        return valor;
    }

    @Override
    public synchronized SaldoReplica lerSaldo(String email) {
        SaldoReplica saldo = saldos.get(email);

        // Se o utilizador ainda não tem registo de saldo nesta réplica,
        // inicializamos com o bónus/saldo padrão de 10 Kz na versão 0
        if (saldo == null) {
            saldo = new SaldoReplica(email, 10, 0);
            saldos.put(email, saldo);
            System.out.println("[Infra " + nome + "] Novo utilizador inicializado na leitura: " + email + " = 10 Kz (v0)");
        }

        return saldo;
    }

    @Override
    public synchronized void escreverSaldo(String email, int valor, long versao) {
        SaldoReplica existing = saldos.get(email);

        // 1. Caso Base: O utilizador ainda não existe na réplica
        if (existing == null) {
            // Como não existe, o valor inicial é o próprio valor enviado (ex: +3000)
            saldos.put(email, new SaldoReplica(email, valor, versao));
            System.out.println("[Infra " + nome + "] Novo utilizador criado com saldo inicial: " + email + " = " + valor + " Kz (v" + versao + ")");
            return;
        }

        // 2. Se a versão que chegou é ESTRITAMENTE NOVA, fazemos a ADIÇÃO
        if (versao > existing.getVersao()) {
            // Pegamos no valor que já existia e ADICIONAMOS o novo valor
            int valorFinal = existing.getValor() + valor;

            // Atualizamos o mapa com o novo saldo acumulado e a nova versão
            saldos.put(email, new SaldoReplica(email, valorFinal, versao));

            System.out.println("[Infra " + nome + "] Saldo ADICIONADO com sucesso: " + email + " -> Antes: " + existing.getValor() + " Kz | Adicionado: " + valor + " Kz | Atual: " + valorFinal + " Kz (v" + versao + ")");
        }
        // 3. Se a versão for IGUAL ou MENOR, ignoramos para não duplicar a soma do dinheiro!
        else {
            System.out.println("[Infra " + nome + "] Ignorada adição repetida/antiga para " + email + ". Esta versão (v" + versao + ") já foi contabilizada no saldo atual.");
        }
    }

    @Override
    public void postarMensagem(String conteudo, String autorEmail, String localNome, int pontosPremio) throws AnunciosLocException {
        System.out.println("[DEBUG] postarMensagem chamado");
        System.out.println("[DEBUG] Conteudo: " + conteudo);
        System.out.println("[DEBUG] Autor: " + autorEmail);
        System.out.println("[DEBUG] Local: " + localNome);
        System.out.println("[DEBUG] Pontos: " + pontosPremio);

        if (localNome == null || !locais.containsKey(localNome)) {
            System.out.println("[DEBUG] Local não existe: " + localNome);
            throw new AnunciosLocException("Local não existe: " + localNome);
        }

        Mensagem mensagem = new Mensagem();
        mensagem.setConteudo(conteudo);
        mensagem.setAutorEmail(autorEmail);
        mensagem.setLocalNome(localNome);
        mensagem.setPontosPremio(pontosPremio);

        mensagens.add(mensagem);
        totalAnuncios++;
        System.out.println("[Infra " + nome + "] Mensagem publicada: " + conteudo);
    }
    @Override
    public int contarMensagens() {
        return mensagens.size();
    }

    @Override
    public Mensagem[] receberMensagens(String email, String localNome) throws AnunciosLocException {
        System.out.println("[DEBUG] receberMensagens chamado para local: " + localNome);

        if (!locais.containsKey(localNome)) {
            throw new AnunciosLocException("Local não existe: " + localNome);
        }

        List<Mensagem> mensagensLocal = new ArrayList<>();
        for (Mensagem msg : mensagens) {
            if (msg.getLocalNome().equals(localNome)) {
                mensagensLocal.add(msg);
                totalEntregas++;
                System.out.println("[Infra " + nome + "] Mensagem entregue a " + email);
            }
        }

        // Retornar como array
        return mensagensLocal.toArray(new Mensagem[0]);
    }

    @Override
    public String ping() {
        return "Infrastructure " + nome + " (ID: " + id + ") está ativa. Conexões: " + conexoesAtuais + "/" + capacidade;
    }

    @Override
    public void clear() {
        conexoesAtuais = 0;
        totalAnuncios = 0;
        totalEntregas = 0;
        locais.clear();
        restricoes.clear();
        saldos.clear();
        mensagens.clear();
        System.out.println("[Infra " + nome + "] Estado limpo");
    }


    @Override
    public String conectarUtilizador(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "Email não fornecido";
        }
        if (conexoesAtuais < capacidade) {
            conexoesAtuais++;
            return "Utilizador " + email + " conectado. Conexões: " + conexoesAtuais + "/" + capacidade;
        } else {
            return "Capacidade esgotada! Não foi possível conectar " + email;
        }
    }

    @Override
    public String desconectarUtilizador(String email) {
        System.out.println("[DEBUG] desconectarUtilizador - email: '" + email + "'");
        if (conexoesAtuais > 0) {
            conexoesAtuais--;
            String msg = "Utilizador " + email + " desconectado. Conexões: " + conexoesAtuais + "/" + capacidade;
            System.out.println("[Infra " + nome + "] " + msg);
            return msg;
        } else {
            return "Não há conexões activas para " + email;
        }
    }

    public String getId() { return id; }

    @Override
    public Mensagem[] listarTodasMensagens() {
        return mensagens.toArray(new Mensagem[0]);
    }
}