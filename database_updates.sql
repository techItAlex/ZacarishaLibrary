-- DATABASE SCHEMA UPDATES FOR NEW FEATURES

-- 1. Update books table with new columns
ALTER TABLE books 
ADD COLUMN IF NOT EXISTS genre_primary VARCHAR(50),
ADD COLUMN IF NOT EXISTS genre_secondary VARCHAR(50),
ADD COLUMN IF NOT EXISTS genre_tertiary VARCHAR(50),
ADD COLUMN IF NOT EXISTS is_free BOOLEAN DEFAULT TRUE,
ADD COLUMN IF NOT EXISTS rental_fee DECIMAL(10,2) DEFAULT 0.00,
ADD COLUMN IF NOT EXISTS total_borrows INT DEFAULT 0,
ADD COLUMN IF NOT EXISTS average_rating DECIMAL(3,2) DEFAULT 0.00;

-- 2. Update borrow_records table with new columns
ALTER TABLE borrow_records 
ADD COLUMN IF NOT EXISTS user_rating INT DEFAULT 0,
ADD COLUMN IF NOT EXISTS actual_return_date DATE,
ADD COLUMN IF NOT EXISTS fee_amount DECIMAL(10,2) DEFAULT 0.00,
ADD COLUMN IF NOT EXISTS is_overdue BOOLEAN DEFAULT FALSE;

-- 3. Update existing books to have default genre
UPDATE books SET genre_primary = genre WHERE genre_primary IS NULL;

-- 4. Set all existing books as free
UPDATE books SET is_free = TRUE WHERE is_free IS NULL;
UPDATE books SET rental_fee = 0.00 WHERE rental_fee IS NULL;

-- 5. Initialize borrow counts
UPDATE books b 
SET total_borrows = (
    SELECT COUNT(*) 
    FROM borrow_records br 
    WHERE br.book_id = b.book_id
);

SELECT 'Database schema updated successfully!' AS message;
