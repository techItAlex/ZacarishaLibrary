# 📚 ZACARISHA LIBRARY - COMPLETE WORKFLOW GUIDE

## 🔄 **HOW THE SYSTEM WORKS**

---

## 👤 **USER WORKFLOW:**

### **1. BROWSING BOOKS**
- Login at `http://localhost:8080`
- Click "Browse Available Books" or go to Shelf → Available Books
- Books are organized by 8 genres (Fantasy, Romcom, SciFi, etc.)
- Filter by: Most Borrowed, Genre, or Alphabetical
- Each book shows:
  - Title & Author
  - Genre tags
  - Rating (⭐ average from users)
  - Price (FREE or $X/day)

### **2. BORROWING A BOOK**
1. Click "Borrow Now" on any available book
2. Modal opens with book details
3. Select days (1-7 days only)
4. System calculates total fee (days × daily rate)
5. Click "Confirm Borrow"
6. Book is now in your "My Borrowed Books" tab
7. Your active borrows count increases (max 5 books)

**Important Rules:**
- Can only borrow 1-7 days
- Maximum 5 books at a time
- Cannot borrow if banned
- Free books cost $0, paid books charge per day

### **3. VIEWING BORROWED BOOKS**
- Go to Shelf → Borrowed Books
- Shows table with:
  - Book Title
  - Borrowed Date
  - Return By Date
  - Status (ACTIVE or RETURNED)
  - Fee Amount

**Note:** Users CANNOT return books themselves!

### **4. RETURNING BOOKS (Admin Only!)**
- Users must contact admin or visit library
- Only admin can mark books as returned
- Admin logs in at `http://localhost:8080/admin-login.html`
- Admin goes to Books → All Borrow Records
- Admin clicks "Return Book" button
- System automatically:
  - Calculates if overdue
  - Applies overdue penalty (2× daily rate)
  - Applies ban if overdue (ban days = overdue days)
  - Updates book availability
  - Decreases user's active borrow count

### **5. RATING BOOKS (After Return)**
- After admin returns your book, it appears in "Rate Your Returned Books" section
- Go to Shelf → Borrowed Books
- Scroll to "⭐ Rate Your Returned Books"
- Click "Rate Now" on any returned book
- Select 1-5 stars
- Click "Submit Rating"
- Rating is added to book's average rating
- Book disappears from unrated list

### **6. VIEWING FEES**
- Go to Fees page
- Shows:
  - Total Fees (all time)
  - Books Borrowed count
  - Active Borrows count
  - Completed count
  - Detailed breakdown table

**Fee Calculation:**
- Free books: $0.00
- Paid books: Days × Daily Rate
- Overdue: (Days Late × Daily Rate × 2) + Normal Fee
- Example: Borrowed for 7 days at $2/day, returned 3 days late
  - Normal: 7 × $2 = $14
  - Overdue: 3 × $2 × 2 = $12
  - Total: $26
  - Ban: 3 days

---

## 🔐 **ADMIN WORKFLOW:**

### **1. ADMIN LOGIN**
- Go to `http://localhost:8080/admin-login.html`
- Email: `admin.mode`
- Password: `admin.pass`
- Click "Admin Login"

### **2. DASHBOARD**
- View statistics:
  - Total Books (110)
  - Total Users (5)
  - Active Borrows
  - Total Revenue

### **3. USER MANAGEMENT**
- Go to Users tab
- View all registered users
- See:
  - User ID, Name, Email, Age
  - Active Borrows (X/5)
  - Status (Active or Banned)
- Click "View History" to see user's complete borrow history

### **4. BOOK MANAGEMENT**
- Go to Books tab
- View all books in system
- See:
  - Book ID, Title, Author
  - Genres (Primary, Secondary, Thirdary)
  - Price (FREE or $X/day)
  - Rating (average from users)
  - Total Borrows count
  - Status (Available or Borrowed)
- Click "Delete" to remove a book

**Add New Book:**
1. Click "+ Add New Book"
2. Fill in:
   - Title
   - Author
   - Primary Genre (required)
   - Secondary Genre (optional)
   - Thirdary Genre (optional)
   - Free Book checkbox
   - Rental Fee (if not free)
3. Click "Add Book"

### **5. RETURNING BOOKS (Most Important!)**
- Stay on Books tab
- Scroll to "All Borrow Records" table
- Find active borrow
- Click "Return Book" button
- System automatically:
  1. Checks if overdue (actual return > expected return date)
  2. Calculates overdue days
  3. Calculates overdue penalty (2× daily rate × overdue days)
  4. Applies ban to user (ban days = overdue days)
  5. Sets book to available
  6. Decreases user's active borrow count
  7. Updates borrow status to "RETURNED"

**Example Return Scenario:**
```
Book: Harry Potter
User: John Doe
Borrowed: April 1, 2026
Expected Return: April 8, 2026 (7 days, $2/day)
Actual Return: April 11, 2026 (by admin)
Days Late: 3 days

Calculation:
- Normal Fee: 7 days × $2 = $14
- Overdue Fee: 3 days × $2 × 2 = $12
- Total Fee: $26
- Ban Until: April 14, 2026 (3 days from now)

Result:
- User pays $26 total
- User banned for 3 days
- Cannot borrow until April 14
- Book becomes available
- User can now rate the book
```

---

## 🎯 **SYSTEM RULES:**

### **Borrow Limits:**
- Min: 1 day
- Max: 7 days
- Max books per user: 5

### **Fee Structure:**
- Free books: $0.00 per day
- Paid books: $1.50 - $3.50 per day (set per book)
- On-time return: Days × Daily Rate
- Late return: (Days × Daily Rate) + (Late Days × Daily Rate × 2)

### **Ban System:**
- Automatic ban on overdue return
- Ban duration = Days overdue
- Cannot borrow during ban
- Example: 5 days late = 5-day ban

### **Rating System:**
- Can only rate after book is returned
- Rating scale: 1-5 stars
- One rating per borrow record
- Updates book's average rating

### **Most Borrowed:**
- Counts only last 30 days
- Updates in real-time
- Shows top books on home page

---

## 🐛 **TROUBLESHOOTING:**

### **"No borrowed books" showing but I borrowed:**
- Make sure backend server is running
- Check browser console (F12) for errors
- Verify you're logged in as correct user
- Try refreshing the page

### **"No fees" showing but I have borrows:**
- Fees only show AFTER admin returns books
- Active borrows don't have final fees yet
- Check if any books have been returned

### **Can't see returned books to rate:**
- Only returned books can be rated
- Admin must mark as returned first
- Check "Borrowed Books" tab for rating section
- Refresh page after admin returns

### **Can't borrow more books:**
- Check if at 5-book limit
- Check if banned (view profile)
- Check if book is available
- Verify server is running

---

## 📊 **COMPLETE FLOW EXAMPLE:**

### **Day 1 (April 1):**
1. John logs in
2. Browses Fantasy genre
3. Finds "Harry Potter" ($0 - FREE)
4. Borrows for 7 days
5. Expected return: April 8

### **Day 8 (April 8):**
- John should return book
- John visits library

### **Day 11 (April 11) - 3 DAYS LATE:**
1. Admin logs in
2. Goes to Books → All Borrow Records
3. Finds John's borrow (ACTIVE)
4. Clicks "Return Book"
5. System calculates:
   - Book was FREE ($0/day)
   - Still FREE even overdue (no penalty for free books)
   - No ban (free books don't trigger bans)
6. Book status: RETURNED
7. John can now rate it

### **Day 11 (Later):**
1. John logs in
2. Goes to Shelf → Borrowed Books
3. Sees "Rate Your Returned Books" section
4. Clicks "Rate Now" on Harry Potter
5. Selects 5 stars
6. Clicks "Submit Rating"
7. Harry Potter's average rating updates

---

## 🔑 **KEY TAKEAWAYS:**

1. ✅ Users can borrow books themselves
2. ❌ Users CANNOT return books themselves
3. ✅ Only admin can return books
4. ✅ Overdue = 2× penalty + ban
5. ✅ Rating only after return
6. ✅ Max 5 books per user
7. ✅ 1-7 days only
8. ✅ Free books exist!

---

**This is the complete workflow! Everything works as designed.** 🎉
