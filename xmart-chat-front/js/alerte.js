function loadAlertes(parcelleId) {
    sendRequest('CHAT.GET_ALERTES', { id: parcelleId }, (response) => {
        const list = document.getElementById('alertesList');
        list.innerHTML = '';

        if (!Array.isArray(response) || response.length === 0) {
            list.innerHTML = '<p class="empty-message">Aucune alerte</p>';
            return;
        }

        response.forEach((a) => {
            const item = document.createElement('div');
            item.className = 'alerte-item';
            item.innerHTML =
                '<span class="alerte-message">' + escapeHtml(a.message) + '</span>' +
                '<span class="alerte-date">' + escapeHtml(a.dateAlerte) + '</span>' +
                '<button class="btn btn-primary btn-sm" onclick="resoudreAlerte(' + a.id + ')">Résoudre</button>';
            list.appendChild(item);
        });
    });
}

function resoudreAlerte(idAlerte) {
    sendRequest('CHAT.RESOUDRE_ALERTE', { idAlerte: idAlerte }, (response) => {
        if (response.error) {
            showToast(response.error, 'error');
            return;
        }
        showToast('Alerte résolue');
        if (window.currentParcelleId) {
            loadAlertes(window.currentParcelleId);
        }
    });
}

function simulerAlerte() {
    if (!window.currentParcelleId) {
        showToast('Erreur: aucune parcelle sélectionnée', 'error');
        return;
    }

    const capteurInfo = document.getElementById('capteurInfo');
    const text = capteurInfo.textContent;
    const minMatch = text.match(/Seuil min\s*:\s*([\d.,]+)/);
    const maxMatch = text.match(/Seuil max\s*:\s*([\d.,]+)/);

    if (!minMatch || !maxMatch) {
        showToast('Seuils du capteur introuvables', 'error');
        return;
    }

    window._simSeuilMin = parseFloat(minMatch[1].replace(',', '.'));
    window._simSeuilMax = parseFloat(maxMatch[1].replace(',', '.'));

    const form = document.getElementById('simulerForm');
    form.classList.remove('hidden');
    document.getElementById('simulerValeur').value = '';
    document.getElementById('simulerValeur').focus();
}

function confirmerSimulation() {
    const valeurStr = document.getElementById('simulerValeur').value;
    document.getElementById('simulerForm').classList.add('hidden');

    if (!valeurStr) return;

    const valeur = parseFloat(valeurStr.replace(',', '.'));
    if (isNaN(valeur)) {
        showToast('Valeur invalide', 'error');
        return;
    }

    const seuilMin = window._simSeuilMin;
    const seuilMax = window._simSeuilMax;

    if (valeur >= seuilMin && valeur <= seuilMax) {
        showToast('Valeur ' + valeur + ' OK (entre ' + seuilMin + ' et ' + seuilMax + ')', 'success');
        return;
    }

    const message = 'ALERTE: Valeur ' + valeur + ' hors seuils [' + seuilMin + ' - ' + seuilMax + ']';
    sendRequest('CHAT.CREER_ALERTE', { parcelleId: window.currentParcelleId, message: message }, (response) => {
        if (response.error) {
            showToast(response.error, 'error');
            return;
        }
        showToast('Alerte créée: ' + message, 'warning');
        loadAlertes(window.currentParcelleId);
    });
}

function annulerSimulation() {
    document.getElementById('simulerForm').classList.add('hidden');
}
