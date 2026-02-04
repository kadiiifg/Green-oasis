package edu.ezip.ing1.pds.business.validation;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Service de validation pour détecter et bloquer les tentatives d'échange
 * conformément à la politique "Il est interdit de faire des échanges"
 */
public class ExchangeValidator {
    
    // Liste des mots-clés interdits liés aux échanges
    private static final List<String> PROHIBITED_KEYWORDS = Arrays.asList(
        "échange", "echang", "exchange",
        "transaction", "transact",
        "acheter", "achat", "buy", "purchase",
        "vendre", "vente", "sell", "sale",
        "payer", "payment", "paiement", "pay",
        "argent", "money", "euro", "dollar",
        "trade", "trading", "trader",
        "commerce", "commercial",
        "prix", "price", "cost", "coût",
        "offre", "offer", "deal"
    );

    /**
     * Vérifie si un message contient des termes liés aux échanges interdits
     * @param message Le message à vérifier
     * @return true si le message contient des termes interdits, false sinon
     */
    public static boolean containsProhibitedExchange(String message) {
        if (message == null || message.trim().isEmpty()) {
            return false;
        }
        
        String lowerCaseMessage = message.toLowerCase();
        
        for (String keyword : PROHIBITED_KEYWORDS) {
            // Recherche de mots complets avec support de la ponctuation
            String regex = "\\b" + Pattern.quote(keyword) + "(?=\\W|$|\\w*)";
            Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
            if (pattern.matcher(lowerCaseMessage).find()) {
                return true;
            }
        }
        
        return false;
    }

    /**
     * Extrait le(s) mot(s) interdit(s) trouvé(s) dans le message
     * @param message Le message à analyser
     * @return Le mot interdit trouvé, ou null si aucun
     */
    public static String getProhibitedTerm(String message) {
        if (message == null || message.trim().isEmpty()) {
            return null;
        }
        
        String lowerCaseMessage = message.toLowerCase();
        
        for (String keyword : PROHIBITED_KEYWORDS) {
            String regex = "\\b" + Pattern.quote(keyword) + "(?=\\W|$|\\w*)";
            Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
            if (pattern.matcher(lowerCaseMessage).find()) {
                return keyword;
            }
        }
        
        return null;
    }

    /**
     * Retourne le message d'interdiction standard en français
     * @return Le message d'avertissement
     */
    public static String getProhibitionMessage() {
        return "⚠️ INTERDIT : Les échanges sont strictement interdits sur cette plateforme. " +
               "Votre message a été bloqué car il contient des termes liés aux échanges commerciaux ou transactions.";
    }

    /**
     * Retourne la raison détaillée du blocage
     * @param term Le terme interdit détecté
     * @return La raison du blocage
     */
    public static String getBlockReason(String term) {
        return String.format("Message bloqué : contient le terme interdit '%s'. " +
               "Politique de la plateforme : Il est interdit de faire des échanges.", term);
    }
}
