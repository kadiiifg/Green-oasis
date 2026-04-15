# Document d'Architecture Technique (DAT)
## Green Oasis — SIRIUS ING1 EPISEN

**Version** : 1.0  
**Date** : Avril 2026  
**Équipe** : Ilyas, Amine, Yahya, Alice

---

## 1. Vue d'ensemble

### 1.1 Contexte du projet
Green Oasis est une application de gestion de jardins et parcelles agricoles avec suivi en temps réel des capteurs IoT. Projet étudiant ING1 EPISEN-UPEC.

### 1.2 Objectifs
- Centraliser la gestion des parcelles et jardins
- Surveiller les capteurs en temps réel (humidité, température, sol)
- Générer des alertes lors du dépassement des seuils
- Fournir une interface admin et utilisateur

---

## 2. Architecture logicielle

### 2.1 Architecture multi-couches

```
┌─────────────────────────────────────────────────────────────┐
│                    FRONTEND (HTML/CSS/JS)                   │
│  ┌─────────────────────────────────────────────────────┐    │
│  │  index.html + WebSocket Client                      │    │
│  │  - Login                                            │    │
│  │  - Dashboard Admin                                  │    │
│  │  - Dashboard Utilisateur                            │    │
│  │  - Gestion Parcelles/Capteurs                       │    │
│  └─────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
                            │
                            │ WebSocket (RFC 6455)
                            │ ws://172.31.249.221:45678
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                    BACKEND (Java 17)                        │
│  ┌─────────────────────────────────────────────────────┐    │
│  │  BackendServer.java                                 │    │
│  │  - ServerSocket                                     │    │
│  │  - WebSocket Handshake                              │    │
│  │  - Traitement commandes (switch/case)               │    │
│  └─────────────────────────────────────────────────────┘    │
│  ┌─────────────────────────────────────────────────────┐    │
│  │  WebRequestHandler.java                             │    │
│  │  - Handshake WebSocket                              │    │
│  │  - Lecture/Écriture frames RFC 6455                 │    │
│  └─────────────────────────────────────────────────────┘    │
│  ┌─────────────────────────────────────────────────────┐    │
│  │  DAO (Data Access Objects)                          │    │
│  │  - UserDao.java        (login, selectAll)           │    │
│  │  - ParcelleDao.java    (CRUD parcelles)             │    │
│  │  - CapteurDao.java     (seuils, count)              │    │
│  │  - PlantDao.java       (plantes)                    │    │
│  └─────────────────────────────────────────────────────┘    │
│  ┌─────────────────────────────────────────────────────┐    │
│  │  ConnectionPool.java                                │    │
│  │  - Pool de connexions JDBC custom                   │    │
│  │  - Gestion des connexions libres/en cours           │    │
│  └─────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
                            │
                            │ JDBC
                            │ mysql-connector-java
                            ▼
┌─────────────────────────────────────────────────────────────┐
│              BASE DE DONNÉES (MySQL 8)                      │
│  Host : 172.31.252.157                                      │
│  Database : greenoasis_db                                   │
│  User : toto / Password : toto                              │
│                                                             │
│  Tables : users, JARDIN, PARCELLE, plantes, capteurs,       │
│           seuil, releves, historiques, alertes, cultiver    │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 Structure Maven multi-module

```
green-oasis/
├── pom.xml (parent)
├── xmart-chat-business-dto/    # Objets métier (AskHello, HelloAnswer, Shutdown)
├── xmart-chat-backend/         # Serveur Java + DAO
└── xmart-chat-cli/             # Client CLI
```

---

## 3. Technologies utilisées

| Couche | Technologie | Version |
|--------|-------------|---------|
| Backend | Java | 17 |
| Build | Maven | 3.x |
| JSON | Jackson | 2.x |
| Base de données | MySQL | 8 |
| Communication | WebSocket | RFC 6455 |
| Frontend | HTML/CSS/JS | Pur (vanilla) |
| Déploiement | VM Linux | École |

### 3.1 Bibliothèques principales (pom.xml)

```xml
<dependencies>
    <!-- JSON -->
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
    </dependency>
    
    <!-- MySQL -->
    <dependency>
        <groupId>mysql</groupId>
        <artifactId>mysql-connector-java</artifactId>
    </dependency>
</dependencies>
```

---

## 4. Modèle de données

### 4.1 Diagramme de classes (simplifié)

```
users (1) ──────< (N) historiquerecommandations
JARDIN (1) ──────< (N) PARCELLE
PARCELLE (1) ────< (N) capteurs
capteurs (1) ────< (1) seuil
PARCELLE (1) ────< (N) releves
releves (1) ──────< (N) alertes
plantes (N) ──────< (N) PARCELLE (via cultiver)
```

### 4.2 Schéma de la base de données

| Table | Colonnes principales |
|-------|---------------------|
| **users** | id_user, nom, email, role (utilisateur/programmeur) |
| **JARDIN** | id_jardin, nom, adresse, date_creation, superficie |
| **PARCELLE** | id_parcelle, nom, surface, type_sol, date_plantation, id_jardin |
| **plantes** | id_plantes, nom, espece, type_de_sol_preferer, besoin_eau |
| **capteurs** | id_capteur, reference, type, modele, date_installation, activite, id_parcelle |
| **seuil** | id_seuil, type_capteur, valeur_min, valeur_max, id_capteur |
| **releves** | id_releve, date_releve, id_capteur, id_parcelle |
| **historiques** | id_historique, date_analyse, type_analyse, resultat, recommandation, id_parcelle |
| **alertes** | id_alerte, date_alerte, message, seuil_atteint, id_releve, id_parcelle |
| **cultiver** | id_parcelle, id_plantes (table de jointure) |

---

## 5. Communication et protocoles

### 5.1 WebSocket (RFC 6455)

Le backend implémente nativement le protocole WebSocket :

1. **Handshake HTTP** : Upgrade vers WebSocket
2. **Frames binaires/texte** : Encodage/décodage manuel
3. **Masquage** : Client→Server masqué, Server→Client non masqué

```java
// Handshake (WebRequestHandler.java)
String accept = Base64.getEncoder().encodeToString(
    MessageDigest.getInstance("SHA-1")
        .digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes())
);
```

### 5.2 Format des messages

**Requête client :**
```json
{
    "request_id": "r1234567890",
    "request_order": "CHAT.LOGIN",
    "request_body": "{\"email\":\"ilyas@greenoasis.fr\"}"
}
```

**Réponse serveur :**
```json
{
    "response_id": "r1234567890",
    "response_body": "{\"nom\":\"Ilyas\",\"role\":\"programmeur\"}"
}
```

### 5.3 Commandes implémentées

| Commande | Rôle | Description |
|----------|------|-------------|
| `CHAT.LOGIN` | Tous | Authentification par email |
| `CHAT.SELECT_USERS` | Admin | Liste des utilisateurs |
| `CHAT.SELECT_PARCELLES` | Tous | Liste des parcelles avec alertes |
| `CHAT.SELECT_PARCELLE_DETAIL` | Tous | Détail d'une parcelle |
| `CHAT.DELETE_PARCELLE` | Admin | Supprimer une parcelle |
| `CHAT.SELECT_CAPTEURS_PARCELLE` | Tous | Capteurs d'une parcelle |
| `CHAT.UPDATE_SEUIL` | Admin | Modifier seuils capteur |
| `CHAT.COUNT_CAPTEURS` | Admin | Nombre de capteurs actifs |
| `CHAT.SELECT_PLANTS` | Tous | Liste des plantes |
| `CHAT.INSERT_PLANT` | Admin | Ajouter une plante |
| `CHAT.DELETE_PLANT` | Admin | Supprimer une plante |

---

## 6. Pool de connexions JDBC

### 6.1 Architecture du pool

```java
ConnectionPool {
    LinkedList<Connection> libres;   // Connexions disponibles
    LinkedList<Connection> enCours;  // Connexions utilisées
}
```

### 6.2 Fonctionnement

1. **Initialisation** : Création de N connexions au démarrage
2. **Acquisition** : `getConnection()` retire une connexion de `libres`
3. **Libération** : `releaseConnection()` retourne la connexion au pool
4. **Fermeture** : `fermerTout()` ferme toutes les connexions

---

## 7. Déploiement

### 7.1 Infrastructure

| Composant | Host | Port | Credentials |
|-----------|------|------|-------------|
| Backend VM | 172.31.249.221 | 45678 | greenoasis / ? |
| Database VM | 172.31.252.157 | 3306 | toto / toto |

### 7.2 Procédure de déploiement

```bash
# 1. Build
mvn clean package -DskipTests

# 2. Déploiement backend
scp xmart-chat-backend/target/*.jar greenoasis@172.31.249.221:~/

# 3. Lancement
ssh greenoasis@172.31.249.221 "java -jar ~/xmart-chat-backend-1.0-SNAPSHOT-jar-with-dependencies.jar"
```

### 7.3 Script de démarrage (start.sh)

```bash
#!/bin/bash
java -jar ~/xmart-chat-backend-1.0-SNAPSHOT-jar-with-dependencies.jar
```

---

## 8. Sécurité

### 8.1 Authentification
- Login par email uniquement (pas de mot de passe)
- Rôles : `utilisateur` ou `programmeur`
- Session WebSocket non persistante

### 8.2 Points d'amélioration
- [ ] Ajouter authentification par mot de passe
- [ ] Implémenter tokens JWT
- [ ] HTTPS/WSS pour les communications
- [ ] Rate limiting sur les commandes

---

## 9. Tests et qualité

### 9.1 Commandes de build
```bash
mvn clean package -DskipTests
```

### 9.2 Fichiers de configuration

**database.properties :**
```properties
db.url=jdbc:mysql://172.31.252.157:3306/greenoasis_db
db.user=toto
db.password=toto
db.pool.size=10
```

---

## 10. Évolutions prévues

### 10.1 Fonctionnalités à implémenter
- [ ] Version avec IA (recommandations intelligentes)
- [ ] Historique des relevés avec graphiques
- [ ] Notifications push pour alertes
- [ ] Export des données (CSV, PDF)

### 10.2 Améliorations techniques
- [ ] Migration vers Spring Boot
- [ ] API REST supplémentaire à WebSocket
- [ ] Containerisation Docker
- [ ] CI/CD avec GitHub Actions

---

## 11. Références

- **GitHub** : https://github.com/kadiiifg/Green-oasis.git
- **WebSocket RFC 6455** : https://datatracker.ietf.org/doc/html/rfc6455
- **Jackson** : https://github.com/FasterXML/jackson

---

*Document généré pour la démonstration finale — ING1 EPISEN UPEC*
