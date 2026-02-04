# Guide d'Utilisation - Green Oasis Web Interface

## 🌿 Bienvenue

Cette interface web vous permet de naviguer dans l'application Green Oasis Chat directement depuis votre navigateur.

## 📖 Démarrage Rapide

### Étape 1 : Ouvrir l'Interface
```bash
# Méthode 1 : Ouvrir directement le fichier
cd web-interface
open index.html

# Méthode 2 : Utiliser un serveur web
python3 -m http.server 8000
# Puis ouvrir http://localhost:8000 dans votre navigateur
```

### Étape 2 : Naviguer dans l'Application

L'interface propose 4 sections principales accessibles via le menu de navigation :

#### 💬 Chat
- Interface de messagerie en temps réel
- Permet d'envoyer et de recevoir des messages
- Affiche l'historique des conversations avec timestamps

**Comment utiliser :**
1. Connectez-vous d'abord via les Paramètres
2. Tapez votre message dans le champ en bas
3. Cliquez sur "Envoyer" ou appuyez sur Entrée
4. Vos messages s'affichent en vert à droite
5. Les réponses apparaissent en gris à gauche

#### 📊 Capteurs
- Visualisation des données des capteurs IoT
- Affiche 6 types de capteurs différents :
  - Température (°C)
  - Humidité (%)
  - Luminosité (lux)
  - CO2 (ppm)
  - Pression (hPa)
  - Qualité de l'Air

**Comment utiliser :**
1. Cliquez sur "📊 Capteurs" dans le menu
2. Les données se chargent automatiquement
3. Cliquez sur "Actualiser les capteurs" pour rafraîchir les données

#### ⚙️ Paramètres
- Configuration de la connexion au serveur
- Paramètres sauvegardés automatiquement

**Comment utiliser :**
1. Entrez l'adresse du serveur (par défaut : localhost)
2. Entrez le port (par défaut : 8080)
3. Cliquez sur "Se connecter"
4. L'indicateur en haut passe au vert quand vous êtes connecté
5. Pour vous déconnecter, cliquez sur "Se déconnecter"

#### ℹ️ À propos
- Informations sur le projet Green Oasis
- Liste des fonctionnalités
- Technologies utilisées

## 🎯 Fonctionnalités Principales

### Navigation
- Cliquez sur n'importe quelle section du menu de gauche
- La section active est mise en surbrillance en vert
- Le contenu change instantanément avec une animation fluide

### Indicateur de Connexion
- Visible en haut de la page
- ⚫ Gris = Non connecté
- 🟢 Vert = Connecté

### Sauvegarde Automatique
- Vos paramètres de connexion sont sauvegardés automatiquement
- Ils sont restaurés à chaque visite

## 📱 Utilisation Mobile

L'interface est entièrement responsive :
- Sur mobile, le menu de navigation se transforme en liste horizontale
- Les cartes de capteurs s'adaptent à la largeur de l'écran
- Toutes les fonctionnalités restent accessibles

## 💡 Conseils d'Utilisation

1. **Premier Lancement** : Allez d'abord dans Paramètres pour configurer votre connexion
2. **Test Rapide** : La connexion fonctionne en mode simulation sans backend actif
3. **Messages Automatiques** : Le système répond automatiquement selon vos messages
4. **Actualisation** : Utilisez F5 pour rafraîchir la page complètement

## 🔧 Dépannage

### L'interface ne charge pas
- Vérifiez que tous les fichiers sont dans le même dossier
- Utilisez un serveur web local au lieu d'ouvrir directement le fichier

### Les messages ne s'envoient pas
- Vérifiez que vous êtes connecté (indicateur vert)
- Allez dans Paramètres et cliquez sur "Se connecter"

### Les styles ne s'affichent pas correctement
- Effacez le cache de votre navigateur (Ctrl+Shift+R)
- Vérifiez que styles.css est dans le même dossier

## 🌐 Navigateurs Supportés

- ✅ Chrome 90+
- ✅ Firefox 88+
- ✅ Safari 14+
- ✅ Edge 90+
- ✅ Opera 76+

## 📚 Pour Aller Plus Loin

Consultez le fichier README.md pour :
- Détails techniques
- Architecture du code
- Personnalisation de l'interface
- Intégration avec le backend

---

**Green Oasis** 🌿 - Navigation intuitive pour votre chat intelligent
