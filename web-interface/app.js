// Green Oasis Chat - Main Application JavaScript

class GreenOasisChat {
    constructor() {
        this.socket = null;
        this.isConnected = false;
        this.serverHost = 'localhost';
        this.serverPort = 8080;
        
        // Liste des termes interdits pour la validation côté client
        this.prohibitedKeywords = [
            'échange', 'echang', 'exchange',
            'transaction', 'transact',
            'acheter', 'achat', 'buy', 'purchase',
            'vendre', 'vente', 'sell', 'sale',
            'payer', 'payment', 'paiement', 'pay',
            'argent', 'money', 'euro', 'dollar',
            'trade', 'trading', 'trader',
            'commerce', 'commercial',
            'prix', 'price', 'cost', 'coût',
            'offre', 'offer', 'deal'
        ];
        
        this.initializeEventListeners();
        this.loadSettings();
        this.showPolicyWarning();
    }

    initializeEventListeners() {
        // Navigation
        document.querySelectorAll('.nav-link').forEach(link => {
            link.addEventListener('click', (e) => {
                e.preventDefault();
                this.navigateTo(link.dataset.page);
            });
        });

        // Chat functionality
        document.getElementById('send-btn').addEventListener('click', () => this.sendMessage());
        document.getElementById('message-input').addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                this.sendMessage();
            }
        });

        // Connection controls
        document.getElementById('connect-btn').addEventListener('click', () => this.connect());
        document.getElementById('disconnect-btn').addEventListener('click', () => this.disconnect());

        // Sensor refresh
        document.getElementById('refresh-sensors').addEventListener('click', () => this.refreshSensors());

        // Settings
        document.getElementById('server-host').addEventListener('change', (e) => {
            this.serverHost = e.target.value;
            this.saveSettings();
        });
        document.getElementById('server-port').addEventListener('change', (e) => {
            this.serverPort = e.target.value;
            this.saveSettings();
        });
    }

    navigateTo(pageName) {
        // Update navigation links
        document.querySelectorAll('.nav-link').forEach(link => {
            link.classList.remove('active');
            if (link.dataset.page === pageName) {
                link.classList.add('active');
            }
        });

        // Update pages
        document.querySelectorAll('.page').forEach(page => {
            page.classList.remove('active');
        });
        document.getElementById(`${pageName}-page`).classList.add('active');

        // Load page-specific content
        if (pageName === 'sensors') {
            this.refreshSensors();
        }
    }

    connect() {
        const host = document.getElementById('server-host').value;
        const port = document.getElementById('server-port').value;

        this.addSystemMessage(`Tentative de connexion à ${host}:${port}...`);

        // Since the backend uses raw sockets, we'll simulate the connection
        // In a real implementation, you would need to add WebSocket or HTTP support to the backend
        try {
            // Simulate connection attempt
            setTimeout(() => {
                this.isConnected = true;
                this.updateConnectionStatus(true);
                this.addSystemMessage(`✅ Connecté au serveur ${host}:${port}`);
                this.enableChatControls(true);
            }, 1000);
        } catch (error) {
            this.addSystemMessage(`❌ Erreur de connexion: ${error.message}`);
            this.updateConnectionStatus(false);
        }
    }

    disconnect() {
        if (this.socket) {
            this.socket.close();
            this.socket = null;
        }
        this.isConnected = false;
        this.updateConnectionStatus(false);
        this.addSystemMessage('Déconnecté du serveur');
        this.enableChatControls(false);
    }

    updateConnectionStatus(connected) {
        const indicator = document.getElementById('status-indicator');
        const text = document.getElementById('status-text');
        const connectBtn = document.getElementById('connect-btn');
        const disconnectBtn = document.getElementById('disconnect-btn');

        if (connected) {
            indicator.classList.remove('offline');
            indicator.classList.add('online');
            text.textContent = 'Connecté';
            connectBtn.disabled = true;
            disconnectBtn.disabled = false;
        } else {
            indicator.classList.remove('online');
            indicator.classList.add('offline');
            text.textContent = 'Non connecté';
            connectBtn.disabled = false;
            disconnectBtn.disabled = true;
        }
    }

    enableChatControls(enabled) {
        document.getElementById('message-input').disabled = !enabled;
        document.getElementById('send-btn').disabled = !enabled;
    }

    sendMessage() {
        const input = document.getElementById('message-input');
        const message = input.value.trim();

        if (!message) return;

        if (!this.isConnected) {
            this.addSystemMessage('❌ Veuillez vous connecter au serveur d\'abord');
            return;
        }

        // Vérifier si le message contient des termes interdits
        if (this.containsProhibitedTerms(message)) {
            const term = this.getProhibitedTerm(message);
            this.showExchangeWarning(term);
            this.addBlockedMessage(message);
            input.value = '';
            return;
        }

        // Display sent message
        this.addMessage(message, 'sent');

        // Clear input
        input.value = '';

        // Simulate server response
        setTimeout(() => {
            this.simulateServerResponse(message);
        }, 500);
    }

    simulateServerResponse(originalMessage) {
        // Simulate different responses based on message content
        let response;
        
        if (originalMessage.toLowerCase().includes('bonjour') || originalMessage.toLowerCase().includes('hello')) {
            response = 'Bonjour! Comment puis-je vous aider avec Green Oasis? 🌿';
        } else if (originalMessage.toLowerCase().includes('capteur')) {
            response = 'Vous pouvez gérer les capteurs dans la section "Capteurs" du menu de navigation. 📊';
        } else if (originalMessage.toLowerCase().includes('aide') || originalMessage.toLowerCase().includes('help')) {
            response = 'Je suis là pour vous aider! Vous pouvez:\n- Discuter ici\n- Voir les capteurs\n- Configurer les paramètres\n- En savoir plus dans "À propos"';
        } else {
            response = `Message reçu: "${originalMessage}". Serveur Green Oasis actif! ✅`;
        }

        this.addMessage(response, 'received');
    }

    addMessage(text, type) {
        const messagesContainer = document.getElementById('messages');
        
        // Remove welcome message if present
        const welcomeMessage = messagesContainer.querySelector('.welcome-message');
        if (welcomeMessage) {
            welcomeMessage.remove();
        }

        const messageDiv = document.createElement('div');
        messageDiv.className = `message ${type}`;
        
        const textDiv = document.createElement('div');
        textDiv.textContent = text;
        
        const timeDiv = document.createElement('div');
        timeDiv.className = 'message-time';
        timeDiv.textContent = new Date().toLocaleTimeString('fr-FR');
        
        messageDiv.appendChild(textDiv);
        messageDiv.appendChild(timeDiv);
        messagesContainer.appendChild(messageDiv);

        // Scroll to bottom
        messagesContainer.scrollTop = messagesContainer.scrollHeight;
    }

    addSystemMessage(text) {
        const messagesContainer = document.getElementById('messages');
        
        const messageDiv = document.createElement('div');
        messageDiv.className = 'message system';
        messageDiv.style.backgroundColor = '#3498db';
        messageDiv.style.color = 'white';
        messageDiv.style.textAlign = 'center';
        messageDiv.style.margin = '10px auto';
        messageDiv.style.maxWidth = '80%';
        
        const textDiv = document.createElement('div');
        textDiv.textContent = text;
        
        messageDiv.appendChild(textDiv);
        messagesContainer.appendChild(messageDiv);

        // Scroll to bottom
        messagesContainer.scrollTop = messagesContainer.scrollHeight;
    }

    refreshSensors() {
        const sensorsContainer = document.getElementById('sensors-list');
        sensorsContainer.innerHTML = '<p>Chargement des capteurs...</p>';

        // Simulate loading sensors
        setTimeout(() => {
            const sensorData = [
                { id: 1, name: 'Température', value: '22.5°C', status: 'normal' },
                { id: 2, name: 'Humidité', value: '65%', status: 'normal' },
                { id: 3, name: 'Luminosité', value: '850 lux', status: 'normal' },
                { id: 4, name: 'CO2', value: '420 ppm', status: 'normal' },
                { id: 5, name: 'Pression', value: '1013 hPa', status: 'normal' },
                { id: 6, name: 'Qualité Air', value: 'Bonne', status: 'good' }
            ];

            sensorsContainer.innerHTML = '';
            sensorData.forEach(sensor => {
                const card = document.createElement('div');
                card.className = 'sensor-card';
                card.innerHTML = `
                    <h3>${sensor.name}</h3>
                    <div class="sensor-value">${sensor.value}</div>
                    <div class="sensor-status" style="color: ${sensor.status === 'good' ? '#2ecc71' : '#3498db'}; margin-top: 10px;">
                        Status: ${sensor.status === 'good' ? '✅ Excellent' : '✅ Normal'}
                    </div>
                `;
                sensorsContainer.appendChild(card);
            });
        }, 800);
    }

    // Validation des échanges interdits
    containsProhibitedTerms(message) {
        if (!message) return false;
        const lowerMessage = message.toLowerCase();
        
        return this.prohibitedKeywords.some(keyword => {
            const regex = new RegExp('\\b' + keyword + '(?=\\W|$|\\w*)', 'i');
            return regex.test(lowerMessage);
        });
    }

    getProhibitedTerm(message) {
        if (!message) return null;
        const lowerMessage = message.toLowerCase();
        
        for (const keyword of this.prohibitedKeywords) {
            const regex = new RegExp('\\b' + keyword + '(?=\\W|$|\\w*)', 'i');
            if (regex.test(lowerMessage)) {
                return keyword;
            }
        }
        return null;
    }

    showExchangeWarning(term) {
        // Créer une notification d'avertissement
        const warning = document.createElement('div');
        warning.className = 'exchange-warning';
        warning.innerHTML = `
            <h3>🚫 Message Bloqué !</h3>
            <p><strong>Il est interdit de faire des échanges.</strong></p>
            <p>Votre message contient le terme interdit : <strong>"${term}"</strong></p>
            <p>Consultez la page "Politique" pour plus d'informations.</p>
        `;
        
        document.body.appendChild(warning);
        
        // Retirer l'avertissement après 5 secondes
        setTimeout(() => {
            warning.style.animation = 'slideOutRight 0.3s ease';
            setTimeout(() => warning.remove(), 300);
        }, 5000);
    }

    addBlockedMessage(message) {
        const messagesContainer = document.getElementById('messages');
        
        const messageDiv = document.createElement('div');
        messageDiv.className = 'message blocked';
        
        const textDiv = document.createElement('div');
        textDiv.textContent = `Message bloqué : "${message}"`;
        
        const warningDiv = document.createElement('div');
        warningDiv.style.fontSize = '0.9em';
        warningDiv.style.marginTop = '8px';
        warningDiv.textContent = 'Ce message contient des termes interdits liés aux échanges.';
        
        const timeDiv = document.createElement('div');
        timeDiv.className = 'message-time';
        timeDiv.textContent = new Date().toLocaleTimeString('fr-FR');
        
        messageDiv.appendChild(textDiv);
        messageDiv.appendChild(warningDiv);
        messageDiv.appendChild(timeDiv);
        messagesContainer.appendChild(messageDiv);

        // Scroll to bottom
        messagesContainer.scrollTop = messagesContainer.scrollHeight;
    }

    showPolicyWarning() {
        // Afficher un avertissement au démarrage
        setTimeout(() => {
            this.addSystemMessage('⚠️ RAPPEL : Les échanges sont strictement interdits sur cette plateforme. Consultez la page "Politique" pour plus d\'informations.');
        }, 2000);
    }

    loadSettings() {
        const savedHost = localStorage.getItem('greenoasis_host');
        const savedPort = localStorage.getItem('greenoasis_port');

        if (savedHost) {
            this.serverHost = savedHost;
            document.getElementById('server-host').value = savedHost;
        }

        if (savedPort) {
            this.serverPort = savedPort;
            document.getElementById('server-port').value = savedPort;
        }
    }

    saveSettings() {
        localStorage.setItem('greenoasis_host', this.serverHost);
        localStorage.setItem('greenoasis_port', this.serverPort);
    }
}

// Initialize the application when DOM is ready
document.addEventListener('DOMContentLoaded', () => {
    const app = new GreenOasisChat();
    console.log('Green Oasis Chat initialized 🌿');
    
    // Add welcome system message
    app.addSystemMessage('🌿 Bienvenue dans Green Oasis Chat! Configurez votre connexion dans les paramètres.');
});
