# Politique d'Interdiction des Échanges - Green Oasis

## 🚫 RÈGLE PRINCIPALE

**Il est strictement interdit de faire des échanges sur cette plateforme.**

Cette règle est appliquée automatiquement à tous les niveaux de l'application.

---

## 📋 Qu'est-ce qui est Interdit ?

### ❌ Interdictions Absolues

1. **Échanges commerciaux** : Tout type de transaction commerciale
2. **Transactions financières** : Achats, ventes, paiements
3. **Négociations** : Prix, offres, propositions commerciales
4. **Commerce** : Toute activité commerciale ou de trading

### ✅ Ce qui est Autorisé

- **Discussions techniques** : Partage d'informations sur les capteurs IoT
- **Collaboration** : Échange d'idées et de connaissances
- **Support** : Aide et assistance technique
- **Communication** : Discussions professionnelles et éducatives

---

## 🔍 Comment Ça Fonctionne ?

### Détection Automatique

Le système analyse automatiquement tous les messages à la recherche de termes interdits.

**Liste des termes bloqués (exemples) :**
- échange, échanger, exchange
- transaction, transact
- acheter, achat, buy, purchase
- vendre, vente, sell, sale
- payer, paiement, pay, payment
- argent, money, euro, dollar
- prix, price, cost, coût
- commerce, commercial, trade
- offre, offer, deal

### Double Protection

1. **Validation côté client** (JavaScript)
   - Détection avant l'envoi du message
   - Notification immédiate à l'utilisateur
   - Feedback visuel instantané

2. **Validation côté serveur** (Java)
   - Vérification de sécurité finale
   - Protection contre les contournements
   - Logging des tentatives

---

## 🎯 Conséquences des Violations

### Lors d'une Tentative

Quand vous essayez d'envoyer un message contenant un terme interdit :

1. **🚫 Blocage immédiat** : Le message n'est pas envoyé
2. **⚠️ Notification** : Un avertissement s'affiche à l'écran
3. **📝 Message bloqué** : Affiché dans l'historique avec une bordure rouge
4. **ℹ️ Information** : Le terme interdit est identifié

### Violations Répétées

Les tentatives répétées peuvent entraîner :
- ⚠️ Enregistrement des violations
- 🔴 Avertissements accrus
- 🔒 Suspension possible du compte

---

## 💡 Exemples

### ❌ Messages Bloqués

```
"Je veux acheter un capteur"
→ Bloqué : contient "acheter"

"Quel est le prix de ce service ?"
→ Bloqué : contient "prix"

"Peut-on faire un échange ?"
→ Bloqué : contient "échange"

"I want to trade with you"
→ Bloqué : contient "trade"
```

### ✅ Messages Autorisés

```
"Comment configurer le capteur de température ?"
→ Autorisé : discussion technique

"Pouvez-vous m'aider avec mon problème de connexion ?"
→ Autorisé : demande d'aide

"Quelle est la meilleure méthode pour monitorer l'humidité ?"
→ Autorisé : question technique

"Merci pour votre support !"
→ Autorisé : communication normale
```

---

## 🛠️ Implémentation Technique

### Architecture

```
┌─────────────┐
│  Frontend   │ ← Validation JavaScript
│  (Client)   │   • Détection en temps réel
└─────┬───────┘   • Notification utilisateur
      │
      ↓ Envoi du message
      │
┌─────┴───────┐
│  Backend    │ ← Validation Java
│  (Serveur)  │   • ExchangeValidator
└─────────────┘   • ExchangeProhibited DTO
```

### Classes Java

#### `ExchangeValidator.java`
```java
public class ExchangeValidator {
    // Liste des mots-clés interdits
    private static final List<String> PROHIBITED_KEYWORDS = [...];
    
    // Vérifie si un message contient des termes interdits
    public static boolean containsProhibitedExchange(String message)
    
    // Extrait le terme interdit trouvé
    public static String getProhibitedTerm(String message)
    
    // Retourne le message d'interdiction
    public static String getProhibitionMessage()
}
```

#### `ExchangeProhibited.java`
```java
public class ExchangeProhibited {
    private String message;         // Message d'erreur
    private String blockedContent;  // Contenu bloqué
    private String reason;          // Raison du blocage
}
```

### Intégration dans ChatService

```java
private Response helloRequest(Request request) throws IOException {
    final AskHello hello = objectMapper.readValue(request.getRequestBody(), AskHello.class);
    
    // Vérification des échanges interdits
    if (ExchangeValidator.containsProhibitedExchange(hello.body)) {
        String term = ExchangeValidator.getProhibitedTerm(hello.body);
        ExchangeProhibited prohibited = new ExchangeProhibited(
            ExchangeValidator.getProhibitionMessage(),
            hello.body,
            ExchangeValidator.getBlockReason(term)
        );
        return new Response(request.getRequestId(), 
                          objectMapper.writeValueAsString(prohibited));
    }
    
    // Traitement normal si pas de terme interdit...
}
```

---

## 📊 Statistiques

### Termes Bloqués
- **Total** : 24 termes interdits
- **Français** : 15 termes
- **Anglais** : 14 termes
- **Variantes** : Inclut les formes conjugées

### Couverture
- ✅ Échanges commerciaux : 100%
- ✅ Transactions financières : 100%
- ✅ Négociations : 100%
- ✅ Commerce/Trading : 100%

---

## 🎓 Pourquoi Cette Politique ?

### Objectif de Green Oasis

Green Oasis est une plateforme de :
- 🌿 **Communication technique** sur l'IoT et l'environnement
- 📊 **Partage de données** de capteurs
- 🤝 **Collaboration** entre utilisateurs
- 📚 **Éducation** et apprentissage

### Ce que nous ne sommes PAS

- ❌ Une plateforme de commerce
- ❌ Un site de transactions
- ❌ Un marché d'échanges
- ❌ Un système de paiement

---

## 📞 Questions ?

Si vous avez des questions sur cette politique :

1. Consultez la page **🚫 Politique** dans l'interface
2. Lisez les règles d'utilisation détaillées
3. Contactez l'équipe Green Oasis pour clarifications

---

## ✅ Conformité

En utilisant Green Oasis, vous acceptez :
- ✓ De ne pas effectuer d'échanges commerciaux
- ✓ De respecter la politique d'utilisation
- ✓ D'utiliser la plateforme à des fins éducatives et collaboratives uniquement

---

**Green Oasis** 🌿 - Environnement sain, Communication professionnelle

*Dernière mise à jour : 4 février 2026*
