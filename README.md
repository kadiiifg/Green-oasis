# Projet SIRIUS — Green-oasis
## EPISEN Ing 1 — 2025-2026

---

## Architecture

```
[CLI - local]  --TCP port 45678-->  [Backend - VM 172.31.249.141]  --JDBC-->  [MySQL - VM 172.31.252.157]
```

## Démarrage

### 1. Base de données (VM MySQL)
```bash
mysql -u root -p < sql/create_tables.sql
```

### 2. Backend (VM backend)
```bash
mvn clean install -DskipTests
java -jar xmart-chat-backend/target/xmart-chat-backend-1.0-SNAPSHOT-jar-with-dependencies.jar
```

### 3. CLI (local)
```bash
java -jar xmart-chat-cli/target/xmart-chat-cli-1.0-SNAPSHOT-jar-with-dependencies.jar select
java -jar xmart-chat-cli/target/xmart-chat-cli-1.0-SNAPSHOT-jar-with-dependencies.jar insert "Ficus" "Ficus elastica"
java -jar xmart-chat-cli/target/xmart-chat-cli-1.0-SNAPSHOT-jar-with-dependencies.jar delete 1
java -jar xmart-chat-cli/target/xmart-chat-cli-1.0-SNAPSHOT-jar-with-dependencies.jar hello "Alice" "Bonjour"
```

## Configuration
- Backend port : `xmart-chat-backend/src/main/resources/chat-backend-server.properties`
- DB connexion : `xmart-chat-backend/src/main/resources/database.properties`
- CLI host/port : `xmart-chat-cli/src/main/resources/chat-cli.properties`
