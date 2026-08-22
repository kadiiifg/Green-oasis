let currentUser = null;

window.addEventListener('DOMContentLoaded', () => {
    const saved = sessionStorage.getItem('greenOasisUser');
    if (saved) {
        currentUser = JSON.parse(saved);
        document.getElementById('userName').textContent = currentUser.prenom + ' ' + currentUser.nom;
        showDashboard();
    }
});

function login() {
    const email = document.getElementById('loginEmail').value.trim();
    const password = document.getElementById('loginPassword').value;

    if (!email || !password) {
        showToast('Veuillez remplir tous les champs', 'error');
        return;
    }

    sendRequest('CHAT.LOGIN', { email: email, password: password }, (response) => {
        if (response.error) {
            showToast(response.error, 'error');
            return;
        }
        currentUser = response;
        sessionStorage.setItem('greenOasisUser', JSON.stringify(currentUser));
        document.getElementById('userName').textContent = currentUser.prenom + ' ' + currentUser.nom;
        showToast('Bienvenue ' + currentUser.prenom + ' !');
        navigateTo('dashboardView');
        loadParcelles();
    });
}

function register() {
    const prenom = document.getElementById('regPrenom').value.trim();
    const nom = document.getElementById('regNom').value.trim();
    const email = document.getElementById('regEmail').value.trim();
    const password = document.getElementById('regPassword').value;

    if (!prenom || !nom || !email || !password) {
        showToast('Veuillez remplir tous les champs', 'error');
        return;
    }

    sendRequest('CHAT.INSERT_USER', { prenom: prenom, nom: nom, email: email, password: password }, (response) => {
        if (response.error) {
            showToast(response.error, 'error');
            return;
        }
        showToast('Compte créé ! Connectez-vous.');
        showView('loginView');
    });
}

function logout() {
    currentUser = null;
    sessionStorage.removeItem('greenOasisUser');
    navigationHistory = []; 
    document.getElementById('loginEmail').value = '';
    document.getElementById('loginPassword').value = '';
    showView('loginView');
}
