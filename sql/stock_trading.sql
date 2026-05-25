-- ============================================================
-- Stock Trading Platform - Complete Database Schema
-- File: stock_trading.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS stock_trading_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE stock_trading_db;

-- ============================================================
-- TABLE: users
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,        -- BCrypt hashed
    full_name   VARCHAR(100) NOT NULL,
    role        ENUM('USER','ADMIN') NOT NULL DEFAULT 'USER',
    balance     DECIMAL(15,2) NOT NULL DEFAULT 100000.00,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login  DATETIME,
    is_active   TINYINT(1) NOT NULL DEFAULT 1,
    INDEX idx_username (username),
    INDEX idx_email    (email)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: stocks
-- ============================================================
CREATE TABLE IF NOT EXISTS stocks (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    symbol          VARCHAR(10)  NOT NULL UNIQUE,
    company_name    VARCHAR(100) NOT NULL,
    current_price   DECIMAL(10,2) NOT NULL,
    open_price      DECIMAL(10,2) NOT NULL,
    high_price      DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    low_price       DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    volume          BIGINT NOT NULL DEFAULT 0,
    market_cap      DECIMAL(20,2),
    sector          VARCHAR(50),
    daily_change    DECIMAL(8,4) NOT NULL DEFAULT 0.00,   -- Percentage
    prev_close      DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    is_active       TINYINT(1) NOT NULL DEFAULT 1,
    last_updated    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_symbol (symbol),
    INDEX idx_sector (sector)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: portfolios  (user holdings)
-- ============================================================
CREATE TABLE IF NOT EXISTS portfolios (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NOT NULL,
    stock_id        INT NOT NULL,
    quantity        INT NOT NULL DEFAULT 0,
    avg_buy_price   DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_invested  DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uq_user_stock (user_id, stock_id),
    FOREIGN KEY (user_id)  REFERENCES users(id)  ON DELETE CASCADE,
    FOREIGN KEY (stock_id) REFERENCES stocks(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: transactions
-- ============================================================
CREATE TABLE IF NOT EXISTS transactions (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NOT NULL,
    stock_id        INT NOT NULL,
    type            ENUM('BUY','SELL') NOT NULL,
    quantity        INT NOT NULL,
    price           DECIMAL(10,2) NOT NULL,
    total_amount    DECIMAL(15,2) NOT NULL,
    profit_loss     DECIMAL(15,2) DEFAULT 0.00,  -- Only for SELL
    transaction_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    notes           VARCHAR(255),
    FOREIGN KEY (user_id)  REFERENCES users(id)  ON DELETE CASCADE,
    FOREIGN KEY (stock_id) REFERENCES stocks(id) ON DELETE CASCADE,
    INDEX idx_user_id  (user_id),
    INDEX idx_stock_id (stock_id),
    INDEX idx_type     (type),
    INDEX idx_date     (transaction_at)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: watchlist
-- ============================================================
CREATE TABLE IF NOT EXISTS watchlist (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL,
    stock_id    INT NOT NULL,
    added_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_watchlist (user_id, stock_id),
    FOREIGN KEY (user_id)  REFERENCES users(id)  ON DELETE CASCADE,
    FOREIGN KEY (stock_id) REFERENCES stocks(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: price_history  (for charts)
-- ============================================================
CREATE TABLE IF NOT EXISTS price_history (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    stock_id    INT NOT NULL,
    price       DECIMAL(10,2) NOT NULL,
    recorded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (stock_id) REFERENCES stocks(id) ON DELETE CASCADE,
    INDEX idx_stock_date (stock_id, recorded_at)
) ENGINE=InnoDB;

-- ============================================================
-- SAMPLE DATA: Admin + Demo Users
-- ============================================================
-- Passwords are BCrypt hashes:
--   admin123  -> hash below
--   demo1234  -> hash below
INSERT INTO users (username, email, password, full_name, role, balance) VALUES
('admin',   'admin@stocktrader.com',  '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8yM6K2eP1MfV5R3OBiS', 'System Administrator', 'ADMIN', 999999.00),
('john_doe','john@example.com',       '$2a$12$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lFe6', 'John Doe',             'USER',  100000.00),
('jane_sm', 'jane@example.com',       '$2a$12$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lFe6', 'Jane Smith',           'USER',  250000.00),
('trader1', 'trader1@example.com',    '$2a$12$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lFe6', 'Mike Trader',          'USER',  500000.00);

-- ============================================================
-- SAMPLE DATA: Stocks
-- ============================================================
INSERT INTO stocks (symbol, company_name, current_price, open_price, high_price, low_price, volume, market_cap, sector, daily_change, prev_close) VALUES
('AAPL',  'Apple Inc.',                  189.30, 188.50, 191.20, 187.80, 58432100, 2940000000000.00, 'Technology',    0.43,  188.50),
('MSFT',  'Microsoft Corporation',       415.20, 412.00, 418.50, 410.30, 22145600, 3080000000000.00, 'Technology',    0.78,  412.00),
('GOOGL', 'Alphabet Inc.',               175.50, 174.00, 177.80, 173.20, 18234500, 2180000000000.00, 'Technology',    0.86,  174.00),
('AMZN',  'Amazon.com Inc.',             182.80, 180.50, 184.60, 179.90, 32456700, 1890000000000.00, 'Consumer',      1.27,  180.50),
('NVDA',  'NVIDIA Corporation',          875.40, 860.00, 889.20, 855.30, 42312800, 2150000000000.00, 'Technology',    1.79,  860.00),
('META',  'Meta Platforms Inc.',         524.60, 519.00, 528.40, 517.20, 14523900, 1320000000000.00, 'Technology',    1.08,  519.00),
('TSLA',  'Tesla Inc.',                  195.60, 198.00, 201.50, 193.20, 87634200, 622000000000.00,  'Automotive',   -1.21,  198.00),
('JPM',   'JPMorgan Chase & Co.',        201.40, 199.50, 203.20, 198.80, 11234500, 578000000000.00,  'Finance',       0.95,  199.50),
('V',     'Visa Inc.',                   279.80, 277.50, 281.60, 276.40, 8765400,  567000000000.00,  'Finance',       0.83,  277.50),
('JNJ',   'Johnson & Johnson',           156.20, 157.80, 158.50, 155.10, 9876500,  377000000000.00,  'Healthcare',   -1.01,  157.80),
('WMT',   'Walmart Inc.',                176.40, 175.00, 177.80, 174.20, 12345600, 472000000000.00,  'Consumer',      0.80,  175.00),
('PG',    'Procter & Gamble Co.',        162.30, 161.50, 163.80, 160.90, 7654300,  383000000000.00,  'Consumer',      0.50,  161.50),
('XOM',   'Exxon Mobil Corporation',     104.50, 103.80, 105.60, 103.20, 23456700, 417000000000.00,  'Energy',        0.68,  103.80),
('BAC',   'Bank of America Corp.',        38.90,  38.50,  39.40,  38.20, 45678900, 306000000000.00,  'Finance',       1.04,   38.50),
('DIS',   'The Walt Disney Company',     106.80, 108.50, 109.20, 106.10, 16789000, 195000000000.00,  'Entertainment', -1.57, 108.50),
('NFLX',  'Netflix Inc.',               620.40, 615.00, 625.80, 613.20, 5678900,  268000000000.00,  'Entertainment', 0.88,  615.00),
('AMD',   'Advanced Micro Devices',      172.30, 169.00, 174.50, 168.20, 38765400, 278000000000.00,  'Technology',    1.95,  169.00),
('PYPL',  'PayPal Holdings Inc.',         62.40,  63.50,  63.80,  62.00, 14567800,  66000000000.00,  'Finance',      -1.73,   63.50),
('INTC',  'Intel Corporation',            30.20,  30.80,  31.10,  30.00, 54321000, 128000000000.00,  'Technology',   -1.95,   30.80),
('SBUX',  'Starbucks Corporation',        76.50,  77.20,  77.80,  76.10, 9876500,   87000000000.00,  'Consumer',     -0.91,   77.20);

-- ============================================================
-- SAMPLE DATA: Some portfolio holdings for demo users
-- ============================================================
INSERT INTO portfolios (user_id, stock_id, quantity, avg_buy_price, total_invested) VALUES
(2, 1,  10, 175.00, 1750.00),   -- john_doe owns 10 AAPL
(2, 2,   5, 395.00, 1975.00),   -- john_doe owns  5 MSFT
(2, 5,   3, 820.00, 2460.00),   -- john_doe owns  3 NVDA
(3, 1,  25, 168.00, 4200.00),   -- jane_sm  owns 25 AAPL
(3, 7,  15, 210.00, 3150.00),   -- jane_sm  owns 15 TSLA
(3, 9,  20, 265.00, 5300.00),   -- jane_sm  owns 20 V
(4, 6,  10, 490.00, 4900.00),   -- trader1  owns 10 META
(4, 17, 30, 155.00, 4650.00);   -- trader1  owns 30 AMD

-- ============================================================
-- SAMPLE DATA: Historical transactions
-- ============================================================
INSERT INTO transactions (user_id, stock_id, type, quantity, price, total_amount, profit_loss, transaction_at) VALUES
(2, 1, 'BUY',  10, 175.00, 1750.00, 0.00,   '2024-10-15 09:35:00'),
(2, 2, 'BUY',   5, 395.00, 1975.00, 0.00,   '2024-10-20 10:12:00'),
(2, 5, 'BUY',   3, 820.00, 2460.00, 0.00,   '2024-11-01 11:45:00'),
(2, 7, 'BUY',  10, 215.00, 2150.00, 0.00,   '2024-11-10 14:20:00'),
(2, 7, 'SELL', 10, 220.00, 2200.00, 50.00,  '2024-11-20 15:30:00'),
(3, 1, 'BUY',  25, 168.00, 4200.00, 0.00,   '2024-09-05 09:00:00'),
(3, 7, 'BUY',  15, 210.00, 3150.00, 0.00,   '2024-09-20 10:30:00'),
(3, 9, 'BUY',  20, 265.00, 5300.00, 0.00,   '2024-10-02 11:15:00'),
(4, 6, 'BUY',  10, 490.00, 4900.00, 0.00,   '2024-08-15 09:45:00'),
(4,17, 'BUY',  50, 148.00, 7400.00, 0.00,   '2024-08-25 13:00:00'),
(4,17, 'SELL', 20, 160.00, 3200.00, 240.00, '2024-09-15 14:30:00');

COMMIT;
