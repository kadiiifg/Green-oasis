let ws = null;
let requestCounter = 0;
const pendingRequests = {};

function connectWebSocket() {
    try {
        ws = new WebSocket('ws://172.31.249.221:45678');

        ws.onopen = () => {
            updateStatus(true);
        };

        ws.onclose = () => {
            updateStatus(false);
            setTimeout(connectWebSocket, 3000);
        };

        ws.onerror = () => {
            updateStatus(false);
        };

        ws.onmessage = (event) => {
            handleResponse(event.data);
        };
    } catch (error) {
        updateStatus(false);
        setTimeout(connectWebSocket, 3000);
    }
}

function sendRequest(order, body, callback) {
    if (!ws || ws.readyState !== WebSocket.OPEN) {
        showToast('Non connecté au serveur', 'error');
        return;
    }

    requestCounter++;
    const requestId = 'req-' + requestCounter;

    pendingRequests[requestId] = callback;

    const message = {
        request_id: requestId,
        request_order: order,
        request_body: body
    };

    ws.send(JSON.stringify(message));
}

function handleResponse(data) {
    try {
        const parsed = JSON.parse(data);
        const response = parsed.response || parsed;
        const requestId = response.request_id;
        
        let body;
        if (typeof response.response_body === 'string') {
            body = JSON.parse(response.response_body);
        } else {
            body = response.response_body;
        }

        const callback = pendingRequests[requestId];
        if (callback) {
            delete pendingRequests[requestId];
            callback(body);
        }
    } catch (e) {
        console.error('Error parsing response', e, data);
    }
}
