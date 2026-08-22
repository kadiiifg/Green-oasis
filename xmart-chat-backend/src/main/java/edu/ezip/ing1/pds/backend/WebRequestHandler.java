package edu.ezip.ing1.pds.backend;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.ezip.ing1.pds.backend.request.Request;
import edu.ezip.ing1.pds.backend.request.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

public class WebRequestHandler extends RequestHandler {
    private final Logger logger = LoggerFactory.getLogger(WebRequestHandler.class);

    protected WebRequestHandler(Socket socket, ChatBackendServer parent) throws IOException {
        super(socket, parent);
    }

    @Override
    public void handle() throws IOException {
        try {
            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();

            doHandshake(in, out);
            logger.info("WebSocket handshake completed with {}", socket.getInetAddress());

            while (true) {
                String message = readTextFrame(in);
                Request request = getRequest(message.getBytes());

                logger.info("WS message from {} : {}", socket.getInetAddress(), request);

                Response response = requestService.handleRequest(request);

                sendTextFrame(out, getResponse(response));
            }

        } catch (EOFException e) {
            logger.info("WebSocket client disconnected {}", socket.getInetAddress());
        } catch (Exception e) {
            logger.error("WebSocket error", e);
        } finally {
            socket.close();
        }
    }
  

    private void doHandshake(InputStream in, OutputStream out) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(in));
        String line;
        String key = null;

        while ((line = reader.readLine()) != null && !line.isEmpty()) {
            if (line.startsWith("Sec-WebSocket-Key:")) {
                key = line.substring(19).trim();
            }
        }

        String accept = Base64.getEncoder().encodeToString(
                MessageDigest.getInstance("SHA-1")
                        .digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes()) // GUID as per RFC 6455
        );

        String response =
                "HTTP/1.1 101 Switching Protocols\r\n" +
                        "Upgrade: websocket\r\n" +
                        "Connection: Upgrade\r\n" +
                        "Sec-WebSocket-Accept: " + accept + "\r\n\r\n";

        out.write(response.getBytes());
        out.flush();
    }

    private String readTextFrame(InputStream in) throws IOException {
        int b1 = in.read();
        int b2 = in.read();

        int opcode = b1 & 0x0F;
        if (opcode == 0x8) throw new EOFException(); // CLOSE frame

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
        out.write(0x81); // FIN + TEXT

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

    private Request getRequest(byte[] requestData) throws IOException, InterruptedException {
        final ObjectMapper mapper = new ObjectMapper();
        final Request request = mapper.readValue(requestData, Request.class);
        logger.debug(request.toString());
        return request;
    }

    private byte[] getResponse(final Response response) throws JsonProcessingException {
        final ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(response);
        logger.info("RESPONSE JSON: {}", json);
        return json.getBytes(StandardCharsets.UTF_8);
    }

}
