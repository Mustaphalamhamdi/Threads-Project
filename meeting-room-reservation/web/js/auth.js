// Authentication JavaScript

document.addEventListener('DOMContentLoaded', function() {
    // Check if already logged in
    if (isLoggedIn()) {
        window.location.href = 'dashboard.html';
        return;
    }

    // Login form handler
    const loginForm = document.getElementById('loginForm');
    if (loginForm) {
        loginForm.addEventListener('submit', handleLogin);
    }

    // Register form handler
    const registerForm = document.getElementById('registerForm');
    if (registerForm) {
        registerForm.addEventListener('submit', handleRegister);
    }
});

// Handle login
async function handleLogin(e) {
    e.preventDefault();

    const username = document.getElementById('username').value;
    const password = document.getElementById('password').value;
    const errorDiv = document.getElementById('loginError');

    errorDiv.textContent = '';

    try {
        // Call SOAP login service via REST proxy or direct SOAP call
        // For simplicity, we'll use a REST endpoint approach
        const response = await fetch(`${API_CONFIG.REST_BASE_URL}/auth/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ username, password })
        });

        if (!response.ok) {
            // If REST auth endpoint doesn't exist, try alternative approach
            // For demo, we'll authenticate via checking users
            const loginSuccess = await authenticateUser(username, password);
            if (loginSuccess) {
                window.location.href = 'dashboard.html';
            } else {
                errorDiv.textContent = 'Invalid username or password';
            }
            return;
        }

        const data = await response.json();
        if (data.success) {
            setCurrentUser(data.data);
            window.location.href = 'dashboard.html';
        } else {
            errorDiv.textContent = data.message || 'Login failed';
        }
    } catch (error) {
        // Fallback: try alternative authentication
        const loginSuccess = await authenticateUser(username, password);
        if (loginSuccess) {
            window.location.href = 'dashboard.html';
        } else {
            errorDiv.textContent = 'Invalid username or password';
        }
    }
}

// Alternative authentication using SOAP service
async function authenticateUser(username, password) {
    try {
        // Create SOAP request for authentication
        const soapRequest = `<?xml version="1.0" encoding="UTF-8"?>
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                          xmlns:soap="http://soap.server.reservation.com/">
            <soapenv:Header/>
            <soapenv:Body>
                <soap:authenticateUser>
                    <username>${username}</username>
                    <password>${password}</password>
                </soap:authenticateUser>
            </soapenv:Body>
        </soapenv:Envelope>`;

        const response = await fetch(`${API_CONFIG.SOAP_BASE_URL}/user`, {
            method: 'POST',
            headers: {
                'Content-Type': 'text/xml;charset=UTF-8',
                'SOAPAction': ''
            },
            body: soapRequest
        });

        const text = await response.text();

        // Parse SOAP response
        const parser = new DOMParser();
        const xmlDoc = parser.parseFromString(text, 'text/xml');

        // Check for success in response
        const successElement = xmlDoc.getElementsByTagName('success')[0];
        if (successElement && successElement.textContent === 'true') {
            // Extract user data from response (inside <user> element)
            const userElement = xmlDoc.getElementsByTagName('user')[0];
            if (userElement) {
                const user = {
                    id: parseInt(userElement.getElementsByTagName('id')[0]?.textContent || '0'),
                    username: userElement.getElementsByTagName('username')[0]?.textContent || username,
                    fullName: userElement.getElementsByTagName('fullName')[0]?.textContent || username,
                    email: userElement.getElementsByTagName('email')[0]?.textContent || '',
                    role: userElement.getElementsByTagName('role')[0]?.textContent || 'USER'
                };
                setCurrentUser(user);
                return true;
            }
        }
        return false;
    } catch (error) {
        console.error('SOAP authentication error:', error);
        // Last resort: demo mode with hardcoded credentials
        return demoLogin(username, password);
    }
}

// Demo login for testing (fallback)
function demoLogin(username, password) {
    const demoUsers = {
        'admin': { password: 'admin123', id: 1, fullName: 'System Administrator', role: 'ADMIN', email: 'admin@company.com' },
        'user': { password: 'user123', id: 2, fullName: 'Regular User', role: 'USER', email: 'user@company.com' }
    };

    const demoUser = demoUsers[username];
    if (demoUser && demoUser.password === password) {
        setCurrentUser({
            id: demoUser.id,
            username: username,
            fullName: demoUser.fullName,
            email: demoUser.email,
            role: demoUser.role
        });
        return true;
    }
    return false;
}

// Handle registration
async function handleRegister(e) {
    e.preventDefault();

    const username = document.getElementById('regUsername').value;
    const password = document.getElementById('regPassword').value;
    const email = document.getElementById('regEmail').value;
    const fullName = document.getElementById('regFullName').value;

    const errorDiv = document.getElementById('registerError');
    const successDiv = document.getElementById('registerSuccess');

    errorDiv.textContent = '';
    successDiv.textContent = '';

    try {
        // Create SOAP request for registration
        const soapRequest = `<?xml version="1.0" encoding="UTF-8"?>
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                          xmlns:soap="http://soap.server.reservation.com/">
            <soapenv:Header/>
            <soapenv:Body>
                <soap:registerUser>
                    <username>${username}</username>
                    <password>${password}</password>
                    <email>${email}</email>
                    <fullName>${fullName}</fullName>
                </soap:registerUser>
            </soapenv:Body>
        </soapenv:Envelope>`;

        const response = await fetch(`${API_CONFIG.SOAP_BASE_URL}/user`, {
            method: 'POST',
            headers: {
                'Content-Type': 'text/xml;charset=UTF-8',
                'SOAPAction': ''
            },
            body: soapRequest
        });

        const text = await response.text();

        // Parse SOAP response
        const parser = new DOMParser();
        const xmlDoc = parser.parseFromString(text, 'text/xml');

        const successElement = xmlDoc.getElementsByTagName('success')[0];
        if (successElement && successElement.textContent === 'true') {
            successDiv.textContent = 'Registration successful! You can now login.';
            document.getElementById('registerForm').reset();
            setTimeout(() => {
                closeRegisterModal();
            }, 2000);
        } else {
            const messageElement = xmlDoc.getElementsByTagName('message')[0];
            errorDiv.textContent = messageElement?.textContent || 'Registration failed';
        }
    } catch (error) {
        console.error('Registration error:', error);
        errorDiv.textContent = 'Registration failed. Please try again.';
    }
}

// Show register modal
function showRegisterModal() {
    document.getElementById('registerModal').classList.add('show');
}

// Close register modal
function closeRegisterModal() {
    document.getElementById('registerModal').classList.remove('show');
    document.getElementById('registerForm').reset();
    document.getElementById('registerError').textContent = '';
    document.getElementById('registerSuccess').textContent = '';
}

// Logout function
function logout() {
    clearCurrentUser();
    window.location.href = 'index.html';
}
