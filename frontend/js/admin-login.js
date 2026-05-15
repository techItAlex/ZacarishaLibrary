const API_URL = 'https://overall-directory-doubling.ngrok-free.dev/api';

function handleAdminLogin(event) {
    event.preventDefault();
    
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;
    const messageDiv = document.getElementById('message');
    
    messageDiv.textContent = 'Logging in...';
    messageDiv.className = 'message';
    
    fetch(`${API_URL}/admin-login`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({ email, password })
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            localStorage.setItem('admin', JSON.stringify(data.user));
            messageDiv.textContent = 'Admin login successful!';
            messageDiv.className = 'message success';
            setTimeout(() => {
                window.location.href = 'admin-dashboard.html';
            }, 1000);
        } else {
            messageDiv.textContent = 'Invalid admin credentials';
            messageDiv.className = 'message error';
        }
    })
    .catch(error => {
        console.error('Error:', error);
        messageDiv.textContent = 'Connection error';
        messageDiv.className = 'message error';
    });
}
