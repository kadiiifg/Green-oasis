let navigationHistory = [];

function showView(viewId) {
    document.querySelectorAll('.view').forEach(v => v.classList.add('hidden'));
    document.getElementById(viewId).classList.remove('hidden');
}

function navigateTo(viewId) {
    const currentView = document.querySelector('.view:not(.hidden)');
    if (currentView) {
        navigationHistory.push(currentView.id);
    }
    showView(viewId);
}

function goBack() {
    const previousView = navigationHistory.pop();
    if (previousView) {
        showView(previousView);
        if (previousView === 'dashboardView') {
            loadParcelles();
        }
    } else {
        showDashboard();
    }
}

function showToast(message, type) {
    const container = document.getElementById('toastContainer');
    const toast = document.createElement('div');
    toast.className = 'toast ' + (type || 'success');
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => toast.remove(), 4000);
}

function updateStatus(connected) {
    const dot = document.getElementById('statusDot');
    const text = document.getElementById('statusText');
    if (connected) {
        dot.classList.add('connected');
        text.textContent = 'Connecté';
    } else {
        dot.classList.remove('connected');
        text.textContent = 'Déconnecté';
    }
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}
