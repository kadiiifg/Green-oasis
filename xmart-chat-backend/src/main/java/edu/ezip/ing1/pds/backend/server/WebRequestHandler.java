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
    private final int firstByte;

    public WebRequestHandler(Socket socket, BackendServer backend, int firstByte) {
        this.socket = socket;
        this.backend = backend;
        this.firstByte = firstByte;
    }

    public void handle() {
        try {
            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();

            doHandshake(in, out);
            System.out.println("[WS] Handshake OK with " + socket.getInetAddress());

            while (true) {
                String message = readTextFrame(in);
                System.out.println("[WS] Message received: " + message);

                Request request = mapper.readValue(message, Request.class);
                Response response = backend.processCommand(request);

                String jsonResponse = mapper.writeValueAsString(response);
                sendTextFrame(out, jsonResponse.getBytes(StandardCharsets.UTF_8));
                System.out.println("[WS] Response sent: " + jsonResponse);
            }
        } catch (EOFException e) {
            System.out.println("[WS] Client disconnected: " + socket.getInetAddress());
        } catch (Exception e) {
            System.err.println("[WS] Error: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    private void doHandshake(InputStream in, OutputStream out) throws Exception {
        PushbackInputStream pis = new PushbackInputStream(in);
        pis.unread(firstByte);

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

    private String readTextFrame(InputStream in) throws IOException {
        int b1 = in.read();
        int b2 = in.read();
        if (b1 == -1 || b2 == -1) throw new EOFException();
        if ((b1 & 0x0F) == 0x8) throw new EOFException();

        int length = b2 & 0x7F;
        if (length == 126) {
            length = (in.read() << 8) | in.read();
        }

        byte[] mask = new byte[4];
        in.read(mask);
        byte[] payload = in.readNBytes(length);
        for (int i = 0; i < payload.length; i++) {
            payload[i] ^= mask[i % 4];
        }

        return new String(payload, StandardCharsets.UTF_8);
    }

    private void sendTextFrame(OutputStream out, byte[] payload) throws IOException {
        out.write(0x81);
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