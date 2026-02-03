package org.example.codigochat;

public class ConfiguracionSSL {
    public static void prepararCertificados() {
        System.setProperty("javax.net.ssl.keyStore", "almacen.jks");
        System.setProperty("javax.net.ssl.keyStorePassword", "123456");
        System.setProperty("javax.net.ssl.trustStore", "almacen.jks");
        System.setProperty("javax.net.ssl.trustStorePassword", "123456");
    }
}