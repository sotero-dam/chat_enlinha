package org.example.codigochat;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLSocket;
import java.io.*;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServidorChat {
    private static final int PORTO = 5000;
    private static final Set<PrintWriter> clientes = new CopyOnWriteArraySet<>();
    private static final ExecutorService pool = Executors.newFixedThreadPool(10);

    public static void main(String[] args) throws Exception {
        ConfiguracionSSL.prepararCertificados();
        SSLServerSocketFactory fabrica = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();

        try (SSLServerSocket servidor = (SSLServerSocket) fabrica.createServerSocket(PORTO)) {
            System.out.println("Servidor iniciado no porto " + PORTO);
            while (true) {
                SSLSocket socket = (SSLSocket) servidor.accept();
                pool.execute(new ManexadorCliente(socket));
            }
        }
    }

    public static void rexistrarLog(String nick, String ip, String evento) {
        try (PrintWriter out = new PrintWriter(new FileWriter("security.log", true))) {
            out.println(LocalDateTime.now() + " - " + ip + " - " + nick + ": " + evento);
        } catch (IOException e) {}
    }

    private static class ManexadorCliente implements Runnable {
        private SSLSocket socket;
        private PrintWriter saida;
        private String nick;

        public ManexadorCliente(SSLSocket socket) { this.socket = socket; }

        public void run() {
            try (BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                saida = new PrintWriter(socket.getOutputStream(), true);
                clientes.add(saida);

                String liña;
                while ((liña = entrada.readLine()) != null) {
                    Mensaxe m = Mensaxe.desdeTexto(liña);
                    procesarMensaxe(m);
                }
            } catch (IOException e) {
            } finally {
                clientes.remove(saida);
                if (nick != null) {
                    rexistrarLog(nick, socket.getInetAddress().toString(), "Desconexión");
                    difundir(new Mensaxe("CHAT", "SERVER", nick + " deixou o chat"));
                }
                try { socket.close(); } catch (IOException e) {}
            }
        }

        private void procesarMensaxe(Mensaxe m) {
            switch (m.getComando()) {
                case "LOGIN" -> {
                    this.nick = m.getRemitente();
                    rexistrarLog(nick, socket.getInetAddress().toString(), "Conexión fetén");
                    difundir(new Mensaxe("CHAT", "SERVER", nick + " conectouse"));
                }
                case "CHAT" -> difundir(m);
                case "PING" -> saida.println(new Mensaxe("PONG", "SERVER", "latencia OK"));
                case "BYE" -> {
                    saida.println(new Mensaxe("BYE", "SERVER", "Desconectado"));
                }
            }
        }

        private void difundir(Mensaxe m) {
            for (PrintWriter c : clientes) {
                c.println(m.toString());
            }
        }
    }
}