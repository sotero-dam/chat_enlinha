package org.example.codigochat;

public class XestorProtocolo {
    public static String formatarParaPantalla(Mensaxe m) {
        return String.format("[%s] %s: %s", m.getComando(), m.getRemitente(), m.getContido());
    }

    public static boolean eComandoValido(String entrada) {
        return entrada != null && entrada.contains("|");
    }
}