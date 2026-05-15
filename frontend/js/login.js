const API_URL = 'https://overall-directory-doubling.ngrok-free.dev/api';

function handleLogin(event) {
    event.preventDefault();
    
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;
    const messageDiv = document.getElementById('message');
    
    messageDiv.textContent = 'Logging in...';
    messageDiv.className = 'message';
    
    fetch(`${API_URL}/login`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({ email, password })
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            localStorage.setItem('user', JSON.stringify(data.user));
            messageDiv.textContent = 'Login successful!';
            messageDiv.className = 'message success';
            setTimeout(() => {
                window.location.href = 'user-dashboard.html';
            }, 1000);
        } else {
            messageDiv.textContent = data.message || 'Invalid email or password';
            messageDiv.className = 'message error';
        }
    })
    .catch(error => {
        console.error('Error:', error);
        messageDiv.textContent = 'Connection error. Make sure server is running.';
        messageDiv.className = 'message error';
    });
}
