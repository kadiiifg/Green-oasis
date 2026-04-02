# 🌿 Green Oasis — SIRIUS ING1 EPISEN

Application de gestion d'un jardin connecté. Elle permet de surveiller des parcelles, des capteurs et des alertes via une interface web communiquant avec un backend Java en WebSocket.

## Architecture

- **xmart-chat-backend** : serveur Java (WebSocket + TCP), connexion MySQL via pool JDBC custom
- **xmart-chat-business-dto** : objets partagés entre modules
- **xmart-chat-cli** : client en ligne de commande pour tester le backend
- **xmart-chat-front** : interface web (HTML/CSS/JS pur)

## Prérequis

- Java 17+
- Maven 3.8+
- MySQL 8+
- Un navigateur web

## Lancer le projet

### 1. Base de données

Connecte-toi à MySQL et exécute le script :

```bash
mysql -u toto -p greenoasis_db < create_tables.sql
```

### 2. Backend

Compile le projet :

```bash
mvn clean package -DskipTests
```

Lance le backend :

```bash
java -jar xmart-chat-backend/target/xmart-chat-backend-1.0-SNAPSHOT-jar-with-dependencies.jar
```

Le serveur démarre sur le port **45678**.

### 3. Frontend

Ouvre le fichier `xmart-chat-front/index.html` dans un navigateur.

## Comptes de test

| Email | Rôle |
|-------|------|
| ilyas@greenoasis.fr | Admin |
| amine@greenoasis.fr | Admin |
| yahya@greenoasis.fr | Admin |
| alice@greenoasis.fr | Utilisateur |
| bob@greenoasis.fr | Utilisateur |

## Équipe

| Membre | Fonctionnalités |
|--------|----------------|
| Ilyas | Login, Users, Delete parcelle, Update seuil |
| Amine | Parcelles (SELECT, DETAIL) |
| Yahya | Capteurs (SELECT, COUNT) |
