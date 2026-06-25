package com.anunciosloc.server;

import com.anunciosloc.infrastructure.SaldoReplica;
import java.util.*;
import java.util.concurrent.*;

public class QuorumManager {
    private static final int N = 3;               // número de réplicas
    private static final int READ_QUORUM = 2;    // pelo menos 2 respostas
    private static final int WRITE_QUORUM = 2;   // escrever em pelo menos 2

    private final List<InfrastructureClient> replicas;

    public QuorumManager(List<InfrastructureClient> replicas) {
        this.replicas = replicas;
        if (replicas.size() != N) {
            throw new IllegalArgumentException("Esperadas exactamente " + N + " réplicas");
        }
    }

    /**
     * Leitura com quorum: obtém saldo da maioria das réplicas e retorna o
     * valor com a versão mais alta (mais recente).
     */
    public SaldoReplica lerSaldo(String email) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(N);
        List<Future<SaldoReplica>> futures = new ArrayList<>();

        // Lança leituras em paralelo para todas as réplicas
        for (InfrastructureClient replica : replicas) {
            futures.add(executor.submit(() -> replica.lerSaldo(email)));
        }

        List<SaldoReplica> resultados = new ArrayList<>();
        for (Future<SaldoReplica> future : futures) {
            try {
                SaldoReplica saldo = future.get(2, TimeUnit.SECONDS);
                if (saldo != null) resultados.add(saldo);
            } catch (TimeoutException | ExecutionException e) {
                System.err.println("Falha ao ler saldo de uma réplica: " + e.getMessage());
            }
        }
        executor.shutdownNow();

        if (resultados.size() < READ_QUORUM) {
            throw new Exception("Não foi possível obter quorum de leitura. Obtidas: " + resultados.size());
        }

        // Escolhe o saldo com a versão mais alta (mais recente)
        return resultados.stream()
                .max(Comparator.comparingLong(SaldoReplica::getVersao))
                .orElseThrow(() -> new Exception("Nenhum saldo válido obtido"));
    }

    /**
     * Escrita com quorum: envia o novo saldo para todas as réplicas,
     * mas só considera sucesso se pelo menos WRITE_QUORUM confirmarem.
     */
    public void escreverSaldo(String email, int novoValor, long novaVersao) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(N);
        List<Future<Void>> futures = new ArrayList<>();

        for (InfrastructureClient replica : replicas) {
            futures.add(executor.submit(() -> {
                replica.escreverSaldo(email, novoValor, novaVersao);
                return null;
            }));
        }

        int sucessos = 0;
        for (Future<Void> future : futures) {
            try {
                future.get(2, TimeUnit.SECONDS);
                sucessos++;
            } catch (TimeoutException | ExecutionException e) {
                System.err.println("Falha ao escrever saldo numa réplica: " + e.getMessage());
            }
        }
        executor.shutdownNow();

        if (sucessos < WRITE_QUORUM) {
            throw new Exception("Não foi possível obter quorum de escrita. Sucessos: " + sucessos);
        }
    }
}