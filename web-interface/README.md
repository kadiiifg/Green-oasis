# Green Oasis - Interface Web de Navigation

🌿 Interface web moderne pour naviguer et interagir avec le système de chat Green Oasis.

## Fonctionnalités

### 🎯 Navigation Intuitive
- Interface à onglets avec navigation fluide
- 4 sections principales :
  - **💬 Chat** : Messagerie en temps réel
  - **📊 Capteurs** : Visualisation des données des capteurs IoT
  - **⚙️ Paramètres** : Configuration de la connexion au serveur
  - **ℹ️ À propos** : Informations sur le projet

### ✨ Caractéristiques
- Design moderne et responsive
- Animations fluides
- Indicateur de statut de connexion
- Interface en français
- Compatible mobile et desktop
- Thème vert "oasis" apaisant

## 🚀 Démarrage Rapide

### Option 1 : Ouvrir directement dans le navigateur
```bash
# Naviguez vers le dossier web-interface
cd web-interface

# Ouvrez index.html dans votre navigateur
# Sur Linux/Mac:
open index.html
# ou
xdg-open index.html

# Sur Windows:
start index.html
```

### Option 2 : Utiliser un serveur web local
```bash
# Avec Python 3
cd web-interface
python3 -m http.server 8000

# Avec Node.js (npx)
cd web-interface
npx http-server -p 8000

# Ensuite ouvrez : http://localhost:8000
```

## 📖 Guide d'Utilisation

### 1. Configuration de la Connexion
1. Cliquez sur **⚙️ Paramètres** dans le menu de navigation
2. Entrez l'adresse du serveur (par défaut : `localhost`)
3. Entrez le port du serveur (par défaut : `8080`)
4. Cliquez sur **Se connecter**

### 2. Utilisation du Chat
1. Une fois connecté, allez dans **💬 Chat**
2. Tapez votre message dans le champ de saisie
3. Appuyez sur **Envoyer** ou appuyez sur `Entrée`
4. Les messages apparaîtront dans la fenêtre de chat

### 3. Visualisation des Capteurs
1. Cliquez sur **📊 Capteurs**
2. Visualisez les données des capteurs en temps réel
3. Cliquez sur **Actualiser les capteurs** pour mettre à jour les données

## 🔧 Architecture Technique

### Frontend
- **HTML5** : Structure sémantique
- **CSS3** : Styles modernes avec variables CSS et animations
- **JavaScript Vanilla** : Logique applicative sans dépendances

### Structure des Fichiers
```
web-interface/
├── index.html      # Page principale
├── styles.css      # Feuille de styles
├── app.js          # Logique JavaScript
└── README.md       # Cette documentation
```

### Classes JavaScript
- `GreenOasisChat` : Classe principale de l'application
  - Gestion de la navigation
  - Gestion de la connexion au serveur
  - Gestion des messages
  - Gestion des capteurs
  - Persistance des paramètres

## 🔌 Intégration avec le Backend

### État Actuel
L'interface web fonctionne en mode simulation car le backend Java utilise actuellement des sockets TCP bruts.

### Pour une Intégration Complète
Pour connecter l'interface web au backend Java, vous devez ajouter l'une de ces solutions :

#### Option A : WebSocket Support
Ajoutez un serveur WebSocket au backend Java :
```java
// Utilisez une bibliothèque comme Java-WebSocket ou Tyrus
```

#### Option B : HTTP REST API
Ajoutez un serveur HTTP REST au backend :
```java
// Utilisez Spring Boot, Spark Java, ou Javalin
```

#### Option C : Proxy WebSocket-to-Socket
Créez un proxy Node.js qui convertit WebSocket ↔ TCP Socket

## 🎨 Personnalisation

### Thème de Couleurs
Les couleurs sont définies dans `styles.css` via des variables CSS :
```css
:root {
    --primary-color: #2ecc71;    /* Vert principal */
    --secondary-color: #27ae60;  /* Vert secondaire */
    --background-color: #f5f7fa; /* Fond */
    /* ... */
}
```

### Modification de l'Interface
- **Navigation** : Modifiez la section `navigation-panel` dans `index.html`
- **Pages** : Ajoutez de nouvelles sections dans `content-area`
- **Styles** : Personnalisez `styles.css`
- **Comportement** : Modifiez les méthodes dans la classe `GreenOasisChat`

## 🌐 Compatibilité

### Navigateurs Supportés
- ✅ Chrome/Edge (90+)
- ✅ Firefox (88+)
- ✅ Safari (14+)
- ✅ Opera (76+)

### Responsive Design
- 📱 Mobile (320px+)
- 💻 Tablet (768px+)
- 🖥️ Desktop (1024px+)

## 🐛 Débogage

### Console JavaScript
Ouvrez la console du navigateur (F12) pour voir :
- Messages de démarrage
- Erreurs éventuelles
- Logs de connexion

### LocalStorage
Les paramètres sont sauvegardés dans le LocalStorage :
- `greenoasis_host` : Hôte du serveur
- `greenoasis_port` : Port du serveur

Pour réinitialiser :
```javascript
localStorage.clear();
```

## 📝 Notes de Version

### v1.0.0 - Interface Initiale
- ✅ Navigation multi-pages
- ✅ Chat avec simulation
- ✅ Visualisation des capteurs
- ✅ Paramètres de connexion
- ✅ Design responsive
- ✅ Interface en français

## 🤝 Contribution

Pour améliorer l'interface web :
1. Ajoutez de nouvelles fonctionnalités dans `app.js`
2. Créez de nouveaux styles dans `styles.css`
3. Ajoutez de nouvelles pages dans `index.html`

## 📄 Licence

Ce projet est développé par EZIP pour le cours d'ingénierie 1.

---

**Green Oasis** 🌿 - Une interface moderne pour un chat intelligent
