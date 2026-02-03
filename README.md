# CHAT PSP - PROBABLEMENTE O MAIS ROSA E BONITO DE CLASE

![img_1.png](img_1.png)

## Nivel 1: Concorrencia e Multicliente
### Neste nivel fixen que o servidor puidera atender a moita xente á vez sen colapsar.

#### Que empreguei:
Un ExecutorService cun FixedThreadPool de 10 fíos.

#### Lóxica: 
En lugar de crear un fío novo por cada persoa (que gastaría moita memoria), o pool xestiona 10 persoas fixas. Usei tamén un CopyOnWriteArraySet para gardar os clientes, o que permite enviar mensaxes a todos de forma segura sen que o programa dea erros se alguén se desconecta nese momento.

## Nivel 2: Comunicación Bidireccional
### Fixen que o servidor e o cliente falaran entre eles correctamente.

#### Que empreguei:
BufferedReader para ler e PrintWriter con autoFlush en true.

#### Lóxica:
O cliente ten un fío dedicado a escoitar o que chega do servidor. Para que a interface non se bloquee mentres espera unha resposta.
## Nivel 3: Protocolo 
### Deseñei un protocolo para server e cliente 

#### Que empreguei: 
O método .split("\\|") e unha clase modelo chamada Mensaxe.

#### Lóxica: 
Creei o formato COMANDO|AUTOR|CONTIDO. Así, cando chega un texto, o programa sepárao en anacos e sabe que facer en cada caso.

## Nivel 4 e 5: Seguridade con SSL/TLS
### Protexín as mensaxes para manter a privacidade.

#### Que empreguei: 
SSLServerSocket e SSLSocket, xunto coa clase System.setProperty para cargar o almacen.jks.

#### Lóxica: 
Antes de abrir os sockets, cargo o ficheiro de chaves co contrasinal. Isto obriga a que o cliente e o servidor fagan un handshake cifrado. Se o certificado non coincide, a conexión córrtase.
## Nivel 6: Interface Gráfica 
### Creei a ventá rosa.

#### Que empreguei:
JFrame, JTextArea, JTextField e moitos obxectos Color.

#### Lóxica:
Usei un BorderLayout para poñer o chat no centro e o campo de texto abaixo. Empreguei SwingUtilities.invokeLater para que, cando chega unha mensaxe por rede, a ventá se actualice sen romper o fío principal da interface.

## Nivel 7: Auditoría e Logs
### Fixen un rexistro de todo o que pasa para que o administrador saiba quen entra e quen sae.

### Que empreguei:
FileWriter en modo append (true) e a clase LocalDateTime.

### Lóxica: 
Creei o método rexistrarLog. Cada vez que hai un LOGIN ou un erro, o servidor escribe unha liña no ficheiro security.log coa data exacta, a IP do cliente e a mensaxe. Usei un bloque try-with-resources para que o ficheiro peche sempre.

![img_2.png](img_2.png)

## Nivel 8: Organización do Código 
### Separei todo en clases para estructurar correctamente o código.

##### Que empreguei:
Separación por responsabilidades (5 clases: ServidorChat, ClienteGUI, Mensaxe, ConfiguracionSSL, XestorProtocolo).

##### Lóxica: 
Apliquei unha versión simplificada do patrón MVC (Modelo-Vista-Controlador). A Mensaxe é o modelo, o ClienteGUI é a vista, e o ServidorChat funciona como o controlador que xestiona todo o tráfico.



![img.png](img.png)
```mermaid
---
config:
  look: handDrawn
  theme: base
---
graph TD
    subgraph Cliente
        C[ClienteGUI] -->|1. Conecta SSL| S
        C -->|2. Envía Mensaxe| M[Mensaxe]
        M -->|3. Saída Stream| S
    end

    subgraph Servidor
        S[ServidorChat] -->|Xestiona| P[Pool de 10 Fíos]
        P -->|Fío por Cliente| H[ManexadorCliente]
        H -->|Rexistra| L[security.log]
        H -->|Valida| SSL[ConfiguracionSSL]
    end

    subgraph Protocolo
        P1[LOGIN] --- Prot["COMANDO|NICK|TEXTO"]
        P2[CHAT] --- Prot
        P3[BYE] --- Prot
    end

    S -.->|Broadcast| C
```

```mermaid
---
config:
  theme: base
  look: handDrawn
---
sequenceDiagram
    participant C as Cliente (Ti)
    participant S as Servidor SSL
    participant L as security.log

    Note over C,S: Handshake SSL (Usa almacen.jks)
    C->>+S: LOGIN|Sofia|Conectado
    S->>L: Rexístrase conexión con éxito
    S-->>-C: CHAT|SERVER|Sofia conectouse
    C->>+S: CHAT|Sofia|Ola a todos!
    Note right of S: O Manexador le a liña
    S-->>-C: CHAT|Sofia|Ola a todos! (Broadcast)
    C->>+S: BYE|Sofia|Saíndo
    S->>L: Rexístrase desconexión
    S-->>-C: BYE|SERVER|Desconectado
```