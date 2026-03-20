package edu.ezip.ing1.pds.backend.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.ezip.ing1.pds.backend.request.Request;
import edu.ezip.ing1.pds.backend.request.Response;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

public class WebRequestHandler {

    private final Socket socket;
    private final BackendServer backend;
    private final ObjectMapper mapper = new ObjectMapper();
    private final int premierOctet; // premier octet déjà lu par BackendServer

    public WebRequestHandler(Socket socket, BackendServer backend, int premierOctet) {
        this.socket       = socket;
        this.backend      = backend;
        this.premierOctet = premierOctet;
    }

    public void handle() {
        try {
            InputStream  in  = socket.getInputStream();
            OutputStream out = socket.getOutputStream();

            doHandshake(in, out);
            System.out.println("[WS] Handshake OK avec " + socket.getInetAddress());

            while (true) {
                String messageJson = readTextFrame(in);
                System.out.println("[WS] Message recu : " + messageJson);

                Request request   = mapper.readValue(messageJson, Request.class);
                // On délègue à BackendServer — pas de duplication de logique
                Response response = backend.traiterCommande(request);

                String reponseJson = mapper.writeValueAsString(response);
                sendTextFrame(out, reponseJson.getBytes(StandardCharsets.UTF_8));
                System.out.println("[WS] Reponse envoyee : " + reponseJson);
            }

        } catch (EOFException e) {
            System.out.println("[WS] Client deconnecte : " + socket.getInetAddress());
        } catch (Exception e) {
            System.err.println("[WS] Erreur : " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    // IA generated code — WebSocket handshake RFC 6455
    private void doHandshake(InputStream in, OutputStream out) throws Exception {
        // On remet le 'G' déjà lu, puis on lit le reste des headers HTTP
        PushbackInputStream pis = new PushbackInputStream(in);
        pis.unread(premierOctet);

        BufferedReader reader = new BufferedReader(new InputStreamReader(pis));
        String line;
        String key = null;
        while ((line = reader.readLine()) != null && !line.isEmpty()) {
            if (line.startsWith("Sec-WebSocket-Key:")) {
                key = line.substring(19).trim();
            }
        }

        String accept = Base64.getEncoder().encodeToString(
            MessageDigest.getInstance("SHA-1")
                .digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes())
        );

        String handshake =
            "HTTP/1.1 101 Switching Protocols\r\n" +
            "Upgrade: websocket\r\n" +
            "Connection: Upgrade\r\n" +
            "Sec-WebSocket-Accept: " + accept + "\r\n\r\n";

        out.write(handshake.getBytes());
        out.flush();
    }

    // IA generated code — lecture frame WebSocket texte (RFC 6455)
    private String readTextFrame(InputStream in) throws IOException {
        int b1 = in.read();
        int b2 = in.read();
        if (b1 == -1 || b2 == -1) throw new EOFException();
        if ((b1 & 0x0F) == 0x8) throw new EOFException(); // CLOSE frame

        int length = b2 & 0x7F;
        if (length == 126) {
            length = (in.read() << 8) | in.read();
        }

        byte[] mask    = new byte[4];
        in.read(mask);
        byte[] payload = in.readNBytes(length);
        for (int i = 0; i < payload.length; i++) {
            payload[i] ^= mask[i % 4];
        }

        return new String(payload, StandardCharsets.UTF_8);
    }

    // IA generated code — envoi frame WebSocket texte (RFC 6455)
    private void sendTextFrame(OutputStream out, byte[] payload) throws IOException {
        out.write(0x81); // FIN=1 + opcode TEXT=1
        if (payload.length <= 125) {
            out.write(payload.length);
        } else {
            out.write(126);
            out.write((payload.length >> 8) & 0xFF);
            out.write(payload.length & 0xFF);
        }
        out.write(payload);
        out.flush();
    }
}
