package edu.ezip.ing1.pds.cli;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.Socket;
import java.util.Properties;
import java.util.UUID;

public class MainCli {
    private static final ObjectMapper mapper = new ObjectMapper();
    private static String host;
    private static int    port;

    public static void main(String[] args) throws Exception {
        chargerConfig();
        System.out.println("Connexion au backend : " + host + ":" + port);

        if (args.length == 0) { afficherAide(); return; }

        switch (args[0].toLowerCase()) {
            case "select":
                System.out.println(envoyerRequete("CHAT.SELECT_PLANTS", "{}"));
                break;
            case "insert":
                if (args.length != 3) { System.out.println("Usage : insert <nom> <espece>"); return; }
                String bodyInsert = "{\"name\":\"" + args[1] + "\",\"species\":\"" + args[2] + "\"}";
                System.out.println(envoyerRequete("CHAT.INSERT_PLANT", bodyInsert));
                break;
            case "delete":
                if (args.length != 2) { System.out.println("Usage : delete <id>"); return; }
                String bodyDelete = "{\"id\":" + args[1] + "}";
                System.out.println(envoyerRequete("CHAT.DELETE_PLANT", bodyDelete));
                break;
            case "hello":
                if (args.length != 3) { System.out.println("Usage : hello <nom> <message>"); return; }
                String bodyHello = "{\"name\":\"" + args[1] + "\",\"body\":\"" + args[2] + "\"}";
                System.out.println(envoyerRequete("CHAT.HELLO", bodyHello));
                break;
            default:
                afficherAide();
        }
    }

    private static String envoyerRequete(String commande, String corps) throws Exception {
        String requeteJson = "{\"request\":{"
            + "\"request_id\":\"" + UUID.randomUUID() + "\","
            + "\"request_order\":\"" + commande + "\","
            + "\"request_body\":" + mapper.writeValueAsString(corps)
            + "}}";
        byte[] requeteBytes = requeteJson.getBytes("UTF-8");

        try (
            Socket socket         = new Socket(host, port);
            DataOutputStream dos  = new DataOutputStream(socket.getOutputStream());
            DataInputStream  dis  = new DataInputStream(socket.getInputStream())
        ) {
            dos.writeInt(requeteBytes.length);
            dos.write(requeteBytes);
            dos.flush();

            int taille = dis.readInt();
            byte[] reponseBytes = new byte[taille];
            dis.readFully(reponseBytes);
            String reponseJson = new String(reponseBytes, "UTF-8");

            JsonNode racine = mapper.readTree(reponseJson);
            return racine.get("response").get("response_body").toString();
        }
    }

    private static void chargerConfig() throws Exception {
        Properties props = new Properties();
        InputStream input = MainCli.class.getClassLoader()
            .getResourceAsStream("chat-cli.properties");
        props.load(input);
        host = props.getProperty("chatServerHost", "localhost");
        port = Integer.parseInt(props.getProperty("chatServerPort", "45678"));
    }

    private static void afficherAide() {
        System.out.println("=== CLI SIRIUS Green-Oasis ===");
        System.out.println("  select                    Lister toutes les plantes");
        System.out.println("  insert <nom> <espece>     Ajouter une plante");
        System.out.println("  delete <id>               Supprimer une plante");
        System.out.println("  hello  <nom> <message>    Tester la connexion");
    }
}
