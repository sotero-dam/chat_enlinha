package org.example.codigochat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.*;
import javax.net.ssl.*;

public class ClienteGUI extends JFrame {
    private JTextArea areaChat = new JTextArea();
    private JTextField campoTexto = new JTextField();
    private PrintWriter saida;
    private String nick;

    public ClienteGUI() {
        nick = "Usuario" + (int)(Math.random() * 100);
        configurarInterface();
        conectarAoServidor();
    }

    // INTERFACE GRAFICA
    private void configurarInterface() {
        setTitle("Chat Deplorable - " + nick);
        setSize(450, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(255, 240, 245));

        areaChat.setEditable(false);
        areaChat.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        areaChat.setBackground(new Color(255, 255, 255));
        areaChat.setForeground(new Color(150, 50, 100));
        areaChat.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(areaChat);
        scroll.setBorder(new LineBorder(new Color(255, 182, 193), 3, true));
        scroll.setBackground(new Color(255, 240, 245));

        campoTexto.setFont(new Font("Segoe UI", Font.BOLD, 14));
        campoTexto.setBackground(new Color(255, 255, 255));
        campoTexto.setForeground(new Color(255, 105, 180));
        campoTexto.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(255, 182, 193), 2, true),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBackground(new Color(255, 240, 245));
        panelPrincipal.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel etiquetaTitulo = new JLabel("Charlas Deplorables", SwingConstants.CENTER);
        etiquetaTitulo.setFont(new Font("Comic Sans MS", Font.BOLD, 22));
        etiquetaTitulo.setForeground(new Color(255, 20, 147));

        panelPrincipal.add(etiquetaTitulo, BorderLayout.NORTH);
        panelPrincipal.add(scroll, BorderLayout.CENTER);
        panelPrincipal.add(campoTexto, BorderLayout.SOUTH);

        add(panelPrincipal);

        campoTexto.addActionListener(e -> {
            if (!campoTexto.getText().trim().isEmpty()) {
                saida.println("CHAT|" + nick + "|" + campoTexto.getText());
                campoTexto.setText("");
            }
        });

        setLocationRelativeTo(null);
    }

    // LOXICA DO CLIENTE
    private void conectarAoServidor() {
        new Thread(() -> {
            try {
                ConfiguracionSSL.prepararCertificados();
                SSLSocketFactory fabrica = (SSLSocketFactory) SSLSocketFactory.getDefault();
                SSLSocket socket = (SSLSocket) fabrica.createSocket("localhost", 5000);

                saida = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                saida.println("LOGIN|" + nick + "|Conectado");

                String recibo;
                while ((recibo = entrada.readLine()) != null) {
                    Mensaxe m = Mensaxe.desdeTexto(recibo);
                    String formato = m.getRemitente() + " di: " + m.getContido() + "\n";
                    SwingUtilities.invokeLater(() -> areaChat.append(formato));
                }
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> areaChat.append("Erro: Servidor non dispoñible.\n"));
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClienteGUI().setVisible(true));
    }
}