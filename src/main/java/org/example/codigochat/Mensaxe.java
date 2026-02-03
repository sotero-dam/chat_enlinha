package org.example.codigochat;

public class Mensaxe {
    private String comando;
    private String remitente;
    private String contido;

    public Mensaxe(String comando, String remitente, String contido) {
        this.comando = comando;
        this.remitente = remitente;
        this.contido = contido;
    }

    public static Mensaxe desdeTexto(String texto) {
        String[] partes = texto.split("\\|", 3);
        if (partes.length < 3) return new Mensaxe("ERROR", "SERVER", "Formato non valido, tia");
        return new Mensaxe(partes[0], partes[1], partes[2]);
    }

    @Override
    public String toString() {
        return comando + "|" + remitente + "|" + contido;
    }

    public String getComando() { return comando; }
    public String getRemitente() { return remitente; }
    public String getContido() { return contido; }
}