(() => {
    const TOKEN_KEY = 'rideflow.authTest.accessToken';
    const TOKEN_TYPE_KEY = 'rideflow.authTest.tokenType';
    const tokenIndicator = document.getElementById('token-indicator');
    const tokenLabel = document.getElementById('token-label');
    const tokenDetail = document.getElementById('token-detail');
    const meButton = document.getElementById('me-button');
    const clearButton = document.getElementById('clear-button');
    const activityLog = document.getElementById('activity-log');

    function savedToken() {
        return sessionStorage.getItem(TOKEN_KEY);
    }

    function showTokenState() {
        const hasToken = Boolean(savedToken());
        tokenIndicator.classList.toggle('active', hasToken);
        tokenLabel.textContent = hasToken ? 'Access token saved in this tab' : 'No access token';
        tokenDetail.textContent = hasToken
            ? 'Ready to call the protected profile endpoint.'
            : 'Sign in to enable the profile check.';
        meButton.disabled = !hasToken;
        clearButton.disabled = !hasToken;
    }

    function showResult(elementId, message, kind = 'success', data = null) {
        const element = document.getElementById(elementId);
        element.hidden = false;
        element.className = `result${kind === 'error' ? ' error' : kind === 'pending' ? ' pending' : ''}`;
        element.replaceChildren();
        const summary = document.createElement('div');
        summary.textContent = message;
        element.append(summary);
        if (data !== null) {
            const details = document.createElement('pre');
            details.textContent = JSON.stringify(data, null, 2);
            element.append(details);
        }
    }

    function hideResult(elementId) {
        const element = document.getElementById(elementId);
        element.hidden = true;
        element.replaceChildren();
    }

    async function readResponse(response) {
        const text = await response.text();
        if (!text) return null;
        try { return JSON.parse(text); }
        catch { return text; }
    }

    function describe(data) {
        if (typeof data === 'string') return data;
        if (data && typeof data === 'object') {
            return data.message || data.error || JSON.stringify(data);
        }
        return 'Request completed.';
    }

    function addLog(route, response, data) {
        if (activityLog.classList.contains('log-empty')) {
            activityLog.classList.remove('log-empty');
            activityLog.replaceChildren();
        }
        const entry = document.createElement('div');
        entry.className = 'log-entry';
        const status = document.createElement('span');
        status.className = `log-status${response.ok ? '' : ' bad'}`;
        status.textContent = `${response.status} ${response.ok ? 'OK' : 'ERROR'}`;
        const path = document.createElement('span');
        path.className = 'log-route';
        path.textContent = route;
        const message = document.createElement('span');
        message.className = 'log-message';
        message.textContent = describe(data);
        entry.append(status, path, message);
        activityLog.prepend(entry);
    }

    async function postJson(route, body) {
        const response = await fetch(route, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        });
        const data = await readResponse(response);
        addLog(route, response, data);
        if (!response.ok) {
            throw new Error(`${response.status}: ${describe(data)}`);
        }
        return data;
    }

    document.getElementById('register-form').addEventListener('submit', async (event) => {
        event.preventDefault();
        const form = event.currentTarget;
        const values = Object.fromEntries(new FormData(form).entries());
        hideResult('register-result');
        showResult('register-result', 'Creating account…', 'pending');
        try {
            const data = await postJson('/api/v1/auth/register', values);
            showResult('register-result', data?.message || 'Registration succeeded.', 'success', data);
        } catch (error) {
            showResult('register-result', error.message || 'Could not reach the Auth Service.', 'error');
        }
    });

    document.getElementById('login-form').addEventListener('submit', async (event) => {
        event.preventDefault();
        const values = Object.fromEntries(new FormData(event.currentTarget).entries());
        hideResult('login-result');
        showResult('login-result', 'Checking credentials…', 'pending');
        try {
            const data = await postJson('/api/v1/auth/login', values);
            if (!data?.accessToken) throw new Error('The response did not include an accessToken.');
            sessionStorage.setItem(TOKEN_KEY, data.accessToken);
            sessionStorage.setItem(TOKEN_TYPE_KEY, data.tokenType || 'Bearer');
            showTokenState();
            showResult('login-result', 'Login succeeded. Token saved for this browser tab.', 'success', {
                tokenType: data.tokenType || 'Bearer',
                token: 'Stored in sessionStorage; hidden from this page.'
            });
        } catch (error) {
            showResult('login-result', error.message || 'Could not reach the Auth Service.', 'error');
        }
    });

    meButton.addEventListener('click', async () => {
        const token = savedToken();
        if (!token) {
            showTokenState();
            return;
        }
        showResult('me-result', 'Loading the current profile…', 'pending');
        try {
            const tokenType = sessionStorage.getItem(TOKEN_TYPE_KEY) || 'Bearer';
            const response = await fetch('/api/v1/auth/me', {
                method: 'GET',
                headers: { 'Authorization': `${tokenType} ${token}` }
            });
            const data = await readResponse(response);
            addLog('/api/v1/auth/me', response, data);
            if (!response.ok) throw new Error(`${response.status}: ${describe(data)}`);
            showResult('me-result', 'Protected request succeeded. The JWT was accepted.', 'success', data);
        } catch (error) {
            showResult('me-result', error.message || 'Could not reach the Auth Service.', 'error');
        }
    });

    clearButton.addEventListener('click', () => {
        sessionStorage.removeItem(TOKEN_KEY);
        sessionStorage.removeItem(TOKEN_TYPE_KEY);
        showTokenState();
        hideResult('me-result');
        showResult('login-result', 'Token cleared from this browser tab. The backend has no logout/revocation endpoint.', 'success');
    });

    document.getElementById('clear-log').addEventListener('click', () => {
        activityLog.replaceChildren();
        activityLog.classList.add('log-empty');
        activityLog.textContent = 'Your request results will appear here.';
    });

    showTokenState();
})();
