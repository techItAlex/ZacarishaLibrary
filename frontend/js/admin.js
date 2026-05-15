const API_URL = 'https://overall-directory-doubling.ngrok-free.dev/api';

window.onload = function() {
    if (!localStorage.getItem('admin')) {
        window.location.href = 'index.html';
        return;
    }
    loadDashboard();
};

// ✅ FIXED: event passed properly
function showAdminPage(event, page) {
    document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
    document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));

    document.getElementById(page + 'Page').classList.add('active');
    event.target.closest('.nav-item').classList.add('active');

    if (page === 'users') loadUsers();
    if (page === 'books') loadBooks();
    if (page === 'dashboard') loadDashboard();
}

function loadDashboard() {
    fetch(`${API_URL}/books`)
        .then(r => r.json())
        .then(d => {
            console.log("Books:", d);
            document.getElementById('totalBooks').textContent = d.books.length;
        })
        .catch(err => console.error("Books error:", err));

    fetch(`${API_URL}/users`)
        .then(r => r.json())
        .then(d => {
            console.log("Users:", d);
            document.getElementById('totalUsers').textContent = d.users.length;
        })
        .catch(err => console.error("Users error:", err));

    fetch(`${API_URL}/all-borrows`)
        .then(r => r.json())
        .then(d => {
            console.log("Borrows:", d);

            const active = d.borrows.filter(b => b.status === 'ACTIVE').length;
            document.getElementById('activeBorrows').textContent = active;

            let totalRevenue = 0;
            d.borrows.forEach(b => {
                totalRevenue += b.fee || 0;
            });

            document.getElementById('totalRevenue').textContent = '$' + totalRevenue.toFixed(2);
        })
        .catch(err => console.error("Borrows error:", err));
}

function loadUsers() {
    fetch(`${API_URL}/users`)
        .then(r => r.json())
        .then(data => {
            const container = document.getElementById('usersContent');
            let html = '<table><tr><th>ID</th><th>Name</th><th>Email</th><th>Age</th><th>Borrows</th><th>Status</th><th>Actions</th></tr>';

            data.users.forEach(u => {
                html += `<tr>
                    <td>${u.userId}</td>
                    <td>${u.name}</td>
                    <td>${u.email}</td>
                    <td>${u.age}</td>
                    <td>${u.activeBorrows}/5</td>
                    <td>${u.isBanned ? '🚫 Banned' : '✅ Active'}</td>
                    <td>
                        <button class="btn btn-primary" onclick="viewUserHistory(${u.userId})">View History</button>
                    </td>
                </tr>`;
            });

            html += '</table>';
            container.innerHTML = html;
        })
        .catch(err => console.error("Users load error:", err));
}

function viewUserHistory(userId) {
    fetch(`${API_URL}/user/history?userId=${userId}`)
        .then(r => r.json())
        .then(data => {
            const container = document.getElementById('historyContent');

            if (!data.borrows || data.borrows.length === 0) {
                container.innerHTML = '<p>No borrow history for this user.</p>';
            } else {
                let html = '<table><tr><th>Book</th><th>Borrowed</th><th>Returned</th><th>Status</th><th>Fee</th><th>Rating</th></tr>';

                data.borrows.forEach(b => {
                    const stars = '⭐'.repeat(b.rating || 0);
                    html += `<tr>
                        <td>${b.bookTitle}</td>
                        <td>${b.borrowDate}</td>
                        <td>${b.returnDate}</td>
                        <td>${b.status}</td>
                        <td>$${(b.fee || 0).toFixed(2)}</td>
                        <td>${b.rating > 0 ? stars : 'Not rated'}</td>
                    </tr>`;
                });

                html += '</table>';
                container.innerHTML = html;
            }

            document.getElementById('historyModal').style.display = 'block';
        })
        .catch(err => console.error("History error:", err));
}

function closeHistoryModal() {
    document.getElementById('historyModal').style.display = 'none';
}

function loadBooks() {
    fetch(`${API_URL}/books`)
        .then(r => r.json())
        .then(data => {
            const container = document.getElementById('booksContent');

            let html = '<table style="margin-top:20px;"><tr><th>ID</th><th>Title</th><th>Author</th><th>Genres</th><th>Price</th><th>Rating</th><th>Borrows</th><th>Status</th><th>Actions</th></tr>';

            data.books.forEach(b => {
                const genres = [b.genrePrimary, b.genreSecondary, b.genreThirdary].filter(g => g).join(', ');

                html += `<tr>
                    <td>${b.bookId}</td>
                    <td>${b.title}</td>
                    <td>${b.author}</td>
                    <td>${genres}</td>
                    <td>${b.isFree ? 'FREE' : '$' + b.rentalFee}</td>
                    <td>⭐ ${(b.averageRating || 0).toFixed(1)}</td>
                    <td>${b.totalBorrows}</td>
                    <td>${b.available ? '✅ Available' : '❌ Borrowed'}</td>
                    <td>
                        <button class="btn btn-danger" onclick="deleteBook(${b.bookId})">Delete</button>
                    </td>
                </tr>`;
            });

            html += '</table>';

            fetch(`${API_URL}/all-borrows`)
                .then(r => r.json())
                .then(borrowData => {
                    let borrowHtml = '<table style="margin-top:20px;"><tr><th>Borrow ID</th><th>User ID</th><th>Book</th><th>Status</th><th>Fee</th><th>Action</th></tr>';

                    borrowData.borrows.forEach(b => {
                        borrowHtml += `<tr>
                            <td>${b.borrowId}</td>
                            <td>${b.userId}</td>
                            <td>${b.bookTitle}</td>
                            <td>${b.status}</td>
                            <td>$${(b.fee || 0).toFixed(2)}</td>
                            <td>
                                ${b.status === 'ACTIVE'
                                    ? `<button onclick="returnBook(${b.borrowId})">Return</button>`
                                    : 'Done'}
                            </td>
                        </tr>`;
                    });

                    borrowHtml += '</table>';

                    container.innerHTML = html + borrowHtml;
                });
        })
        .catch(err => console.error("Books load error:", err));
}

function deleteBook(bookId) {
    if (!confirm('Delete this book?')) return;

    fetch(`${API_URL}/books/delete?bookId=${bookId}`, {
        method: 'DELETE'
    })
    .then(r => r.json())
    .then(data => {
        if (data.success) {
            alert('Deleted!');
            loadBooks();
        }
    })
    .catch(err => console.error("Delete error:", err));
}

function returnBook(borrowId) {
    fetch(`${API_URL}/return`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({borrowId})
    })
    .then(r => r.json())
    .then(data => {
        if (data.success) {
            alert('Returned!');
            loadBooks();
            loadDashboard();
        }
    })
    .catch(err => console.error("Return error:", err));
}

function showAddBookForm() {
    document.getElementById('addBookModal').style.display = 'block';
}

function closeAddBookModal() {
    document.getElementById('addBookModal').style.display = 'none';
}

function toggleFee() {
    const isFree = document.getElementById('isFree').checked;
    document.getElementById('feeGroup').style.display = isFree ? 'none' : 'block';
}

function handleAddBook(event) {
    event.preventDefault();

    const data = {
        title: document.getElementById('bookTitle').value,
        author: document.getElementById('bookAuthor').value,
        genrePrimary: document.getElementById('genrePrimary').value,
        genreSecondary: document.getElementById('genreSecondary').value,
        genreThirdary: document.getElementById('genreThirdary').value,
        isFree: document.getElementById('isFree').checked,
        rentalFee: document.getElementById('rentalFee').value
    };

    fetch(`${API_URL}/books/add`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(data)
    })
    .then(r => r.json())
    .then(res => {
        if (res.success) {
            alert('Added!');
            closeAddBookModal();
            loadBooks();
        }
    })
    .catch(err => console.error("Add book error:", err));
}

function logout() {
    localStorage.removeItem('admin');
    window.location.href = 'index.html';
}