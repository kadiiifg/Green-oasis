function showDashboard() {
    sessionStorage.removeItem('greenOasisParcelleId');
    navigateTo('dashboardView');
    loadParcelles();
}

function loadParcelles() {
    if (!currentUser) return;

    sendRequest('CHAT.GET_USER_PARCELLES', { userId: currentUser.id }, (response) => {
        const list = document.getElementById('parcellesList');
        list.innerHTML = '';

        if (!Array.isArray(response) || response.length === 0) {
            list.innerHTML = '<p class="empty-message">Aucune parcelle. Créez-en une !</p>';
            return;
        }

        response.forEach((item) => {
            const parts = item.split('|');
            const id = parts[0];
            const nom = parts[1];
            const surface = parts[2];
            const typeSol = parts[3];
            const adresse = parts[4];

            const card = document.createElement('div');
            card.className = 'parcelle-card';
            card.innerHTML =
                '<h3>' + escapeHtml(nom) + '</h3>' +
                '<p>Surface : ' + escapeHtml(surface) + ' m²</p>' +
                '<p>Sol : ' + escapeHtml(typeSol) + '</p>' +
                '<p>' + escapeHtml(adresse) + '</p>' +
                '<div class="card-actions">' +
                '<button class="btn btn-primary btn-sm" onclick="showParcelleDetail(' + id + ')">Détail</button>' +
                '<button class="btn btn-danger btn-sm" onclick="deleteParcelle(' + id + ')">Supprimer</button>' +
                '</div>';
            list.appendChild(card);
        });
    });
}
