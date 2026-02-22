package edu.ezip.ing1.pds;

import edu.ezip.ing1.pds.config.ChatCliConfig;
import edu.ezip.ing1.pds.service.ChatService;

import java.io.IOException;

/**
 * Point d'entrée du CLI SIRIUS.
 *
 * Utilisation (après mvn package) :
 *   java -jar xmart-chat-cli-...-jar-with-dependencies.jar <commande> [arguments]
 *
 * Commandes :
 *   hello  <nom> <message>   →  envoie un message au serveur
 *   select                   →  liste toutes les plantes
 *   insert <nom> <espece>    →  insère une nouvelle plante
 *   delete <id>              →  supprime la plante avec cet ID
 *   shutdown <raison>        →  arrête le serveur
 */
public class MainChatCli {

    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            printUsage();
            return;
        }

        // Charger la configuration (host et port du backend depuis chat-cli.properties)
        ChatCliConfig config = ChatCliConfig.loadProperties();
        System.out.println("Connexion au backend : " + config.getChatServerHost()
                + ":" + config.getChatServerPort());

        ChatService service = new ChatService(config);
        String cmd = args[0].toLowerCase();

        switch (cmd) {
            case "hello":
                if (args.length != 3) {
                    System.out.println("Usage : hello <nom> <message>");
                    return;
                }
                service.sendHello(args[1], args[2]);
                break;

            case "select":
                service.selectPlants();
                break;

            case "insert":
                if (args.length != 3) {
                    System.out.println("Usage : insert <nom> <espece>");
                    return;
                }
                service.insertPlant(args[1], args[2]);
                break;

            case "delete":
                if (args.length != 2) {
                    System.out.println("Usage : delete <id>");
                    return;
                }
                try {
                    int id = Integer.parseInt(args[1]);
                    service.deletePlant(id);
                } catch (NumberFormatException e) {
                    System.out.println("L'ID doit être un entier. Ex : delete 3");
                }
                break;

            case "shutdown":
                if (args.length != 2) {
                    System.out.println("Usage : shutdown <raison>");
                    return;
                }
                service.sendShutdown(args[1]);
                break;

            default:
                System.out.println("Commande inconnue : " + cmd);
                printUsage();
        }
    }

    private static void printUsage() {
        System.out.println("=== CLI SIRIUS ===");
        System.out.println("Commandes disponibles :");
        System.out.println("  hello  <nom> <message>   Envoyer un message");
        System.out.println("  select                   Lister toutes les plantes");
        System.out.println("  insert <nom> <espece>    Insérer une plante");
        System.out.println("  delete <id>              Supprimer une plante par ID");
        System.out.println("  shutdown <raison>        Arrêter le serveur");
    }
}
