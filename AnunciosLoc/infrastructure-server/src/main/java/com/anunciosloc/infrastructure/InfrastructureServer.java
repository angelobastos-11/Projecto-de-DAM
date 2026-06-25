package com.anunciosloc.infrastructure;

import com.anunciosloc.common.models.Coordenadas;
import jakarta.xml.ws.Endpoint;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;

public class InfrastructureServer {

    private final Server jettyServer;
    private final Endpoint endpoint;
    private final String id;
    private final String nome;

    public InfrastructureServer(String id, String nome, Coordenadas coordenadas, int capacidade, int premioEntrega, int porta) {
        this.id = id;
        this.nome = nome;

        // Usar a implementação correta
        InfrastructureWS ws = new InfrastructureWS(id, nome, coordenadas, capacidade, premioEntrega);

        // Publicar com JAX-WS
        String url = "http://localhost:" + porta + "/infrastructure";
        endpoint = Endpoint.publish(url, ws);

        // Jetty para servir também
        jettyServer = new Server(porta + 1);
        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");
        jettyServer.setHandler(context);

        System.out.println("[Infrastructure] " + nome + " (" + id + ") iniciada em " + url);
        System.out.println("[Infrastructure] Coordenadas: " + coordenadas);
        System.out.println("[Infrastructure] Capacidade: " + capacidade + ", Prémio: " + premioEntrega);
    }

    public void start() throws Exception {
        jettyServer.start();
        System.out.println("[Infrastructure] " + nome + " pronta para receber pedidos");
    }

    public void stop() throws Exception {
        endpoint.stop();
        jettyServer.stop();
        System.out.println("[Infrastructure] " + nome + " parada");
    }

    public String getId() { return id; }
    public String getNome() { return nome; }

    // Main para executar standalone
    public static void main(String[] args) {
        System.setProperty("file.encoding", "UTF-8");

        if (args.length < 7) {
            System.out.println("Uso: java -jar infrastructure-server.jar <id> <nome> <lat> <lon> <capacidade> <premio> <porta>");
            System.out.println("Exemplo: infraCC1 LargoIndependencia -8.8383 13.2344 100 5 8080");
            System.out.println("NOTA: nomes sem espaços no Windows (use LargoIndependencia em vez de \"Largo Independencia\")");
            System.exit(1);
        }

        String id = args[0];
        String nome = args[1];
        double lat = Double.parseDouble(args[2]);
        double lon = Double.parseDouble(args[3]);
        int capacidade = Integer.parseInt(args[4]);
        int premio = Integer.parseInt(args[5]);
        int porta = Integer.parseInt(args[6]);

        Coordenadas coords = new Coordenadas(lat, lon);
        InfrastructureServer server = new InfrastructureServer(id, nome, coords, capacidade, premio, porta);

        try {
            server.start();
            System.out.println("Servidor pronto. Pressione ENTER para parar...");
            System.in.read();
            server.stop();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}