window.currentParcelleId = null;

window.addEventListener('DOMContentLoaded', () => {
    const savedParcelle = sessionStorage.getItem('greenOasisParcelleId');
    if (savedParcelle && currentUser) {
        window.currentParcelleId = parseInt(savedParcelle);
        showParcelleDetail(window.currentParcelleId);
    }
});

function showCreateParcelle() {
    navigateTo('createParcelleView');
}

function createParcelle() {
    const nom = document.getElementById('parcelleNom').value.trim();
    const surface = parseFloat(document.getElementById('parcelleSurface').value);
    const typeSol = document.getElementById('parcelleTypeSol').value.trim();
    const adresse = document.getElementById('parcelleAdresse').value.trim();
    const capteurType = document.getElementById('capteurType').value;
    const seuilMin = parseFloat(document.getElementById('seuilMin').value);
    const seuilMax = parseFloat(document.getElementById('seuilMax').value);

    if (!nom || isNaN(surface) || !typeSol || !adresse || isNaN(seuilMin) || isNaN(seuilMax)) {
        showToast('Veuillez remplir tous les champs', 'error');
        return;
    }

    if (seuilMin >= seuilMax) {
        showToast('Le seuil min doit être inférieur au seuil max', 'error');
        return;
    }

    sendRequest('CHAT.CREATE_PARCELLE', {
        userId: currentUser.id,
        nom: nom,
        surface: surface,
        typeSol: typeSol,
        adresse: adresse,
        capteurType: capteurType,
        seuilMin: seuilMin,
        seuilMax: seuilMax
    }, (response) => {
        if (response.error) {
            showToast(response.error, 'error');
            return;
        }
        showToast('Parcelle créée !');
        showDashboard();
    });
}

function deleteParcelle(id) {
    if (!confirm('Supprimer cette parcelle ?')) return;

    sendRequest('CHAT.DELETE_PARCELLE', { id: id }, (response) => {
        if (response.error) {
            showToast(response.error, 'error');
            return;
        }
        showToast('Parcelle supprimée');
        loadParcelles();
    });
}

function showParcelleDetail(id) {
    window.currentParcelleId = id;
    sessionStorage.setItem('greenOasisParcelleId', id);
    navigateTo('parcelleDetailView');

    sendRequest('CHAT.GET_PARCELLE_DETAIL', { id: id }, (response) => {
        if (response.error) {
            showToast(response.error, 'error');
            return;
        }

        document.getElementById('parcelleInfo').innerHTML =
            '<h3>' + escapeHtml(response.nom) + '</h3>' +
            '<p>Surface : ' + response.surface + ' m²</p>' +
            '<p>Type de sol : ' + escapeHtml(response.type_sol) + '</p>' +
            '<p>Adresse : ' + escapeHtml(response.adresse) + '</p>';

        const capteurDiv = document.getElementById('capteurInfo');
        if (response.capteur) {
            capteurDiv.innerHTML =
                '<h3>Capteur</h3>' +
                '<p>Type : ' + escapeHtml(response.capteur.type) + '</p>' +
                '<p>Seuil min : ' + response.capteur.seuil_min + '</p>' +
                '<p>Seuil max : ' + response.capteur.seuil_max + '</p>';
        } else {
            capteurDiv.innerHTML = '<h3>Capteur</h3><p class="empty-message">Aucun capteur</p>';
        }

        renderPlantes(response.plantes);

        loadPlantsSelect();

        loadAlertes(id);
    });
}

function renderPlantes(plantes) {
    const list = document.getElementById('plantesList');
    list.innerHTML = '';

    if (!plantes || plantes.length === 0) {
        list.innerHTML = '<p class="empty-message">Aucune plante</p>';
        return;
    }

    plantes.forEach((p) => {
        const item = document.createElement('div');
        item.className = 'plant-item';
        item.innerHTML =
            '<span>' + escapeHtml(p.nom) + ' <em>(' + escapeHtml(p.espece) + ')</em></span>' +
            '<button class="btn btn-danger btn-sm" onclick="removePlant(' + p.id + ')">Retirer</button>';
        list.appendChild(item);
    });
}

function loadPlantsSelect() {
    sendRequest('CHAT.GET_ALL_PLANTS', {}, (response) => {
        const select = document.getElementById('plantSelect');
        select.innerHTML = '';
        if (Array.isArray(response)) {
            response.forEach((p) => {
                const option = document.createElement('option');
                option.value = p.id;
                option.textContent = p.nom + ' (' + p.espece + ')';
                select.appendChild(option);
            });
        }
    });
}

function addPlant() {
    const planteId = parseInt(document.getElementById('plantSelect').value);
    if (!planteId || !currentParcelleId) return;

    sendRequest('CHAT.ADD_PLANT', { parcelleId: currentParcelleId, planteId: planteId }, (response) => {
        if (response.error) {
            showToast(response.error, 'error');
            return;
        }
        showToast('Plante ajoutée');
        showParcelleDetail(currentParcelleId);
    });
}

function removePlant(planteId) {
    if (!currentParcelleId) return;

    sendRequest('CHAT.REMOVE_PLANT', { parcelleId: currentParcelleId, planteId: planteId }, (response) => {
        if (response.error) {
            showToast(response.error, 'error');
            return;
        }
        showToast('Plante retirée');
        showParcelleDetail(currentParcelleId);
    });
}
