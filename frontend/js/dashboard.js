const API_URL = 'https://overall-directory-doubling.ngrok-free.dev/api';
let currentUser = null;
let selectedBookId = null;
let selectedBorrowId = null;
let selectedRating = 0;

window.onload = function() {
    const userStr = localStorage.getItem('user');
    if (!userStr) {
        window.location.href = 'index.html';
        return;
    }
    currentUser = JSON.parse(userStr);
    document.getElementById('userName').textContent = currentUser.name;
    document.getElementById('borrowCount').textContent = currentUser.activeBorrows || 0;

    // moved here (fix duplicate loader issue)
    const daysInput = document.getElementById('borrowDays');
    if (daysInput) {
        daysInput.addEventListener('input', calculateTotalFee);
    }

    loadAvailableBooks();
};

function showPage(pageName, event) {
    document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
    document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));
    document.getElementById(pageName + 'Page').classList.add('active');

    if (event) {
        event.target.closest('.nav-item').classList.add('active');
    }
    
    if (pageName === 'shelf') {
        document.getElementById('shelfSub').style.display = 'block';
    } else {
        document.getElementById('shelfSub').style.display = 'none';
    }
    
    if (pageName === 'fees') loadFees();
    if (pageName === 'profile') loadProfile();
}

function showShelfTab(tab) {
    document.querySelectorAll('.shelf-tab').forEach(t => t.classList.remove('active'));
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    
    if (tab === 'available') {
        document.getElementById('availableTab').classList.add('active');
        document.querySelectorAll('.tab-btn')[0].classList.add('active');
        loadAvailableBooks();
    } else {
        document.getElementById('borrowedTab').classList.add('active');
        document.querySelectorAll('.tab-btn')[1].classList.add('active');
        loadBorrowedBooks();
    }
}

function applySorting() {
    const sortType = document.getElementById('sortFilter').value;
    if (sortType === 'most-borrowed') {
        loadMostBorrowed();
    } else if (sortType === 'genre') {
        loadAvailableBooks();
    } else if (sortType === 'alphabetical') {
        loadAvailableAlphabetical();
    }
}

function loadAvailableBooks() {
    fetch(`${API_URL}/books`)
        .then(async r => {
            const text = await r.text();
            console.log("RAW RESPONSE:", text);
            return JSON.parse(text);
        })
        .then(data => displayBooksByGenre(data.books))
        .catch(err => console.error("ERROR:", err));
}

function loadMostBorrowed() {
    fetch(`${API_URL}/books/most-borrowed`)
        .then(r => r.json())
        .then(data => {
            const container = document.getElementById('booksContent');
            container.innerHTML = '<div class="genre-section"><h2>Most Borrowed (Last 30 Days)</h2><div class="books-scroll"></div></div>';
            const scroll = container.querySelector('.books-scroll');
            data.books.forEach(book => {
                scroll.innerHTML += createBookCard(book);
            });
        })
        .catch(err => console.error(err));
}

function loadAvailableAlphabetical() {
    fetch(`${API_URL}/books`)
        .then(r => r.json())
        .then(data => {
            const books = data.books.sort((a, b) => a.title.localeCompare(b.title));
            const container = document.getElementById('booksContent');
            container.innerHTML = '<div class="genre-section"><h2>All Books (A-Z)</h2><div class="books-scroll"></div></div>';
            const scroll = container.querySelector('.books-scroll');
            books.forEach(book => {
                scroll.innerHTML += createBookCard(book);
            });
        })
        .catch(err => console.error(err));
}

function displayBooksByGenre(books) {
    const container = document.getElementById('booksContent');
    const genres = ['Fantasy', 'Romcom', 'SciFi', 'Drama', 'Educational', 'Thriller', 'Psychological', 'Self-Improvement'];
    
    container.innerHTML = '';
    
    container.innerHTML = '<div class="genre-section"><h2>📈 Most Borrowed</h2><div class="books-scroll" id="mostBorrowedScroll"></div></div>';
    fetch(`${API_URL}/books/most-borrowed`)
        .then(r => r.json())
        .then(data => {
            const scroll = document.getElementById('mostBorrowedScroll');
            data.books.forEach(book => {
                scroll.innerHTML += createBookCard(book);
            });
        });
    
    genres.forEach(genre => {
        const genreBooks = books.filter(b => 
            b.genrePrimary === genre || b.genreSecondary === genre || b.genreTertiary === genre
        );
        
        if (genreBooks.length > 0) {
            const section = document.createElement('div');
            section.className = 'genre-section';
            section.innerHTML = `<h2>${genre}</h2><div class="books-scroll"></div>`;
            
            const scroll = section.querySelector('.books-scroll');
            genreBooks.forEach(book => {
                scroll.innerHTML += createBookCard(book);
            });
            
            container.appendChild(section);
        }
    });
}

function createBookCard(book) {
    const rating = book.averageRating || 0;
    const stars = '⭐'.repeat(Math.round(rating));
    const emptyStars = '☆'.repeat(5 - Math.round(rating));

    return `
        <div class="book-card">
            <div class="book-cover">📖</div>
            <div class="book-info">
                <div class="book-title">${book.title}</div>
                <div class="book-author">by ${book.author}</div>
                <div class="book-genres">
                    <span class="genre-tag">${book.genrePrimary}</span>
                    ${book.genreSecondary ? '<span class="genre-tag">' + book.genreSecondary + '</span>' : ''}
                </div>
                <div class="book-rating">${stars}${emptyStars} ${rating.toFixed(1)}</div>
                <div class="book-price ${book.isFree ? '' : 'paid'}">
                    ${book.isFree ? 'FREE' : '$' + book.rentalFee + '/day'}
                </div>
                <button class="btn-borrow" onclick="openBorrowModal(${book.bookId}, '${book.title.replace(/'/g, "\\'")}', ${book.rentalFee})">
                    Borrow Now
                </button>
            </div>
        </div>
    `;
}

// rest of your code stays EXACTLY the same...

function openBorrowModal(bookId, title, fee) {
    selectedBookId = bookId;
    document.getElementById('modalBookTitle').textContent = title;
    document.getElementById('modalBookFee').textContent = fee === 0 ? 'FREE' : '$' + fee + ' per day';
    document.getElementById('borrowModal').style.display = 'block';
    calculateTotalFee();
}

function closeBorrowModal() {
    document.getElementById('borrowModal').style.display = 'none';
}

function calculateTotalFee() {
    const days = document.getElementById('borrowDays').value;
    const feeText = document.getElementById('modalBookFee').textContent;
    const fee = feeText === 'FREE' ? 0 : parseFloat(feeText.replace('$', '').split(' ')[0]);
    document.getElementById('totalFeeDisplay').textContent = 'Total: $' + (fee * days).toFixed(2);
}

function confirmBorrow() {
    const days = parseInt(document.getElementById('borrowDays').value);
    
    fetch(`${API_URL}/borrow`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({userId: currentUser.userId, bookId: selectedBookId, days})
    })
    .then(r => r.json())
    .then(data => {
        if (data.success) {
            alert('Book borrowed successfully!');
            closeBorrowModal();
            currentUser.activeBorrows = (currentUser.activeBorrows || 0) + 1;
            document.getElementById('borrowCount').textContent = currentUser.activeBorrows;
            loadAvailableBooks();
        } else {
            alert(data.message || 'Failed to borrow');
        }
    })
    .catch(err => alert('Error: ' + err));
}

function loadBorrowedBooks() {
    fetch(`${API_URL}/my-borrows?userId=${currentUser.userId}`)
        .then(r => r.json())
        .then(data => {
            console.log('Borrowed books data:', data); // Debug
            const container = document.getElementById('borrowedContent');
            
            if (!data.borrows || data.borrows.length === 0) {
                container.innerHTML = `
                    <div style="text-align:center; padding:50px; color:var(--gold-light);">
                        <h3 style="font-family: 'Cinzel', serif; color:var(--text-gold);">📚 No Borrowed Books</h3>
                        <p style="margin-top:20px;">You haven't borrowed any books yet.</p>
                        <button class="btn-primary" onclick="showPage('shelf'); showShelfTab('available');" style="margin-top:30px; width:auto; padding:15px 40px;">
                            Browse Books
                        </button>
                    </div>
                `;
                return;
            }
            
            let html = '<h3 style="font-family: \'Cinzel\', serif; color:var(--text-gold); margin-bottom:20px;">📖 Your Active Borrows</h3>';
            html += '<table><tr><th>Book Title</th><th>Borrowed Date</th><th>Return By</th><th>Status</th><th>Fee</th></tr>';
            
            data.borrows.forEach(b => {
                const statusColor = b.status === 'ACTIVE' ? '#4a7c29' : '#c9a055';
                html += `<tr>
                    <td><strong>${b.bookTitle}</strong></td>
                    <td>${b.borrowDate}</td>
                    <td>${b.returnDate}</td>
                    <td style="color:${statusColor}; font-weight:bold;">${b.status}</td>
                    <td>$${b.fee ? b.fee.toFixed(2) : '0.00'}</td>
                </tr>`;
            });
            html += '</table>';
            
            html += `
                <div style="margin-top:30px; padding:20px; background:rgba(201,160,85,0.1); border:2px solid var(--gold-dark); border-radius:10px;">
                    <h4 style="color:var(--text-gold); font-family:'Cinzel',serif; margin-bottom:10px;">ℹ️ How to Return Books</h4>
                    <p style="color:var(--gold-light);">Books can only be returned by an administrator. Please visit the library or contact an admin to return your books. After return, you can rate the books here!</p>
                </div>
            `;
            
            // Show unrated returned books
            fetch(`${API_URL}/unrated?userId=${currentUser.userId}`)
                .then(r => r.json())
                .then(unratedData => {
                    console.log('Unrated books:', unratedData); // Debug
                    if (unratedData.borrows && unratedData.borrows.length > 0) {
                        html += '<h3 style="margin-top:40px; font-family: \'Cinzel\', serif; color:var(--text-gold);">⭐ Rate Your Returned Books</h3>';
                        html += '<div class="books-scroll" style="margin-top:20px;">';
                        unratedData.borrows.forEach(b => {
                            html += `
                                <div class="book-card">
                                    <div class="book-cover">📖</div>
                                    <div class="book-info">
                                        <div class="book-title">${b.bookTitle}</div>
                                        <p style="font-size:12px; color:var(--gold-light); margin:10px 0;">Returned: ${b.returnDate || 'Recently'}</p>
                                        <button class="btn-borrow" onclick="rateBookPrompt(${b.borrowId}, '${b.bookTitle.replace(/'/g, "\\'")}')">
                                            ⭐ Rate Now
                                        </button>
                                    </div>
                                </div>
                            `;
                        });
                        html += '</div>';
                    }
                    container.innerHTML = html;
                })
                .catch(err => {
                    console.error('Error loading unrated books:', err);
                    container.innerHTML = html;
                });
        })
        .catch(err => {
            console.error('Error loading borrowed books:', err);
            document.getElementById('borrowedContent').innerHTML = `
                <div style="color:#ff6b6b; padding:20px; text-align:center;">
                    <h3>Error Loading Books</h3>
                    <p>Could not connect to server. Please make sure the backend is running.</p>
                    <p style="font-size:12px; margin-top:10px;">Error: ${err.message}</p>
                </div>
            `;
        });
}

function rateBookPrompt(borrowId, title) {
    selectedBorrowId = borrowId;
    document.getElementById('ratingBookTitle').textContent = title;
    document.getElementById('ratingModal').style.display = 'block';
    selectedRating = 0;
    document.querySelectorAll('.star').forEach(star => star.classList.remove('active'));
}

function closeRatingModal() {
    document.getElementById('ratingModal').style.display = 'none';
    selectedRating = 0;
}

function setRating(rating) {
    selectedRating = rating;
    document.querySelectorAll('.star').forEach((star, idx) => {
        star.classList.toggle('active', idx < rating);
    });
}

function submitRating() {
    if (selectedRating === 0) {
        alert('Please select a rating');
        return;
    }
    
    fetch(`${API_URL}/rate`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({borrowId: selectedBorrowId, rating: selectedRating})
    })
    .then(r => r.json())
    .then(data => {
        if (data.success) {
            alert('Rating submitted! Thank you!');
            closeRatingModal();
            loadBorrowedBooks();
        } else {
            alert('Failed to rate: ' + (data.message || 'Unknown error'));
        }
    });
}

function loadFees() {
    fetch(`${API_URL}/fees?userId=${currentUser.userId}`)
        .then(r => r.json())
        .then(data => {
            console.log('Fees data:', data); // Debug
            const container = document.getElementById('feesContent');
            
            if (!data.records || data.records.length === 0) {
                container.innerHTML = `
                    <div style="text-align:center; padding:50px; color:var(--gold-light);">
                        <h3 style="font-family: 'Cinzel', serif; color:var(--text-gold);">💰 No Fees Yet</h3>
                        <p style="margin-top:20px;">You don't have any borrowing history yet.</p>
                        <button class="btn-primary" onclick="showPage('shelf'); showShelfTab('available');" style="margin-top:30px; width:auto; padding:15px 40px;">
                            Start Borrowing
                        </button>
                    </div>
                `;
                return;
            }
            
            const totalFees = data.totalFees || 0;
            const paidCount = data.records.filter(r => r.status === 'RETURNED').length;
            const activeCount = data.records.filter(r => r.status === 'ACTIVE').length;
            
            container.innerHTML = `
                <div class="stats-grid">
                    <div class="stat-card">
                        <h3>$${totalFees.toFixed(2)}</h3>
                        <p>Total Fees</p>
                    </div>
                    <div class="stat-card">
                        <h3>${data.records.length}</h3>
                        <p>Books Borrowed</p>
                    </div>
                    <div class="stat-card">
                        <h3>${activeCount}</h3>
                        <p>Active Borrows</p>
                    </div>
                    <div class="stat-card">
                        <h3>${paidCount}</h3>
                        <p>Completed</p>
                    </div>
                </div>
                
                <h2 style="font-family:'Cinzel',serif; color:var(--text-gold); margin:40px 0 20px 0;">📋 Fee Breakdown</h2>
                
                <table>
                    <tr>
                        <th>Book Title</th>
                        <th>Borrowed Date</th>
                        <th>Return Date</th>
                        <th>Status</th>
                        <th>Fee Amount</th>
                    </tr>
                    ${data.records.map(r => {
                        const statusColor = r.status === 'ACTIVE' ? '#4a7c29' : r.status === 'RETURNED' ? '#c9a055' : '#8b2e2e';
                        return `
                            <tr>
                                <td><strong>${r.bookTitle}</strong></td>
                                <td>${r.borrowDate}</td>
                                <td>${r.returnDate}</td>
                                <td style="color:${statusColor}; font-weight:bold;">${r.status}</td>
                                <td style="color:var(--text-gold); font-weight:bold;">$${(r.fee || 0).toFixed(2)}</td>
                            </tr>
                        `;
                    }).join('')}
                </table>
                
                <div style="margin-top:30px; padding:20px; background:rgba(201,160,85,0.1); border:2px solid var(--gold-dark); border-radius:10px;">
                    <h4 style="color:var(--text-gold); font-family:'Cinzel',serif; margin-bottom:10px;">💡 Fee Information</h4>
                    <ul style="color:var(--gold-light); line-height:1.8;">
                        <li>Free books have $0.00 fees</li>
                        <li>Paid books charge per day (e.g., $2.00/day)</li>
                        <li>Overdue books are charged 2× the daily rate</li>
                        <li>Late returns result in temporary bans</li>
                    </ul>
                </div>
            `;
        })
        .catch(err => {
            console.error('Error loading fees:', err);
            document.getElementById('feesContent').innerHTML = `
                <div style="color:#ff6b6b; padding:20px; text-align:center;">
                    <h3>Error Loading Fees</h3>
                    <p>Could not connect to server. Please make sure the backend is running.</p>
                    <p style="font-size:12px; margin-top:10px;">Error: ${err.message}</p>
                </div>
            `;
        });
}

function loadProfile() {
    const container = document.getElementById('profileContent');
    container.innerHTML = `
        <div class="stats-grid">
            <div class="stat-card">
                <h3>${currentUser.name}</h3>
                <p>Name</p>
            </div>
            <div class="stat-card">
                <h3>${currentUser.email}</h3>
                <p>Email</p>
            </div>
            <div class="stat-card">
                <h3>${currentUser.activeBorrows}/5</h3>
                <p>Active Borrows</p>
            </div>
            <div class="stat-card">
                <h3>${currentUser.isBanned ? '🚫 Banned' : '✅ Active'}</h3>
                <p>Status</p>
            </div>
        </div>
    `;
}

function logout() {
    localStorage.removeItem('user');
    window.location.href = 'index.html';
}

// Update total fee when days change
document.addEventListener('DOMContentLoaded', function() {
    const daysInput = document.getElementById('borrowDays');
    if (daysInput) {
        daysInput.addEventListener('input', calculateTotalFee);
    }
});
