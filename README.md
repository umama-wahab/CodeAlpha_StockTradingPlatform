# 📈 Stock Trading Platform

A professional, full-featured stock trading simulation desktop application built with **Java 17 + JavaFX + MySQL**, following clean MVC architecture and OOP principles.

---

## ✨ Features

| Feature | Details |
|---|---|
| 🔐 Authentication | Register / Login with BCrypt password hashing |
| 📊 Live Market | 20 stocks with real-time simulated price updates every 3 seconds |
| 💹 Buy / Sell | Full order execution with balance and share validation |
| 💼 Portfolio | Holdings tracker with live P&L calculation |
| 📋 History | Complete transaction history with CSV export |
| ⭐ Watchlist | Pin favourite stocks for quick monitoring |
| ⚙ Admin Panel | Platform-wide user and trade management (admin only) |
| 🌙 Themes | Dark mode (default) and Light mode with toggle switch |
| 📥 Export | Portfolio and transactions to CSV / TXT |

---

## 🛠 Prerequisites

| Tool | Version |
|---|---|
| Java JDK | 17 or later |
| Maven | 3.8+ |
| MySQL | 8.0+ |
| IntelliJ IDEA | 2022+ (recommended) |

---

## 🗄 MySQL Setup

### 1. Start MySQL
```bash
# Linux / macOS
sudo service mysql start
# or
mysql.server start

# Windows — start via MySQL Workbench or Services
```

### 2. Import the schema
```bash
mysql -u root -p < sql/stock_trading.sql
```

Or paste the contents of `sql/stock_trading.sql` into MySQL Workbench and execute.

### 3. Configure connection
Edit `src/main/java/com/stocktrading/database/DatabaseConfig.java`:

```java
public static final String HOST     = "localhost";
public static final int    PORT     = 3306;
public static final String DATABASE = "stock_trading_db";
public static final String USERNAME = "root";
public static final String PASSWORD = "your_mysql_password_here";
```

---

## 🚀 Running the Application

### Option A — Maven command line
```bash
cd StockTradingPlatform
mvn clean javafx:run
```

### Option B — IntelliJ IDEA
1. Open IntelliJ IDEA → **File → Open** → select the `StockTradingPlatform` folder
2. Wait for Maven to download dependencies (first run may take a minute)
3. Right-click `src/main/java/com/stocktrading/Main.java` → **Run 'Main'**

> **Note for Java 17+:** If you get module errors, add these VM options:
> ```
> --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml
> ```
> Or use the Maven plugin which handles this automatically.

---

## 👤 Demo Accounts

| Username | Password | Role | Starting Balance |
|---|---|---|---|
| `admin` | `admin123` | Admin | $999,999 |
| `john_doe` | `demo1234` | User | $100,000 |
| `jane_sm` | `demo1234` | User | $250,000 |
| `trader1` | `demo1234` | User | $500,000 |

---

## 📁 Project Structure

```
StockTradingPlatform/
├── pom.xml                          # Maven build file
├── sql/
│   └── stock_trading.sql            # Complete DB schema + sample data
├── README.md
└── src/main/
    ├── java/com/stocktrading/
    │   ├── Main.java                 # Application entry point
    │   ├── model/
    │   │   ├── User.java
    │   │   ├── Stock.java
    │   │   ├── Transaction.java
    │   │   └── PortfolioHolding.java
    │   ├── database/
    │   │   ├── DatabaseConfig.java   # ← Edit your DB credentials here
    │   │   ├── DatabaseManager.java
    │   │   ├── UserDAO.java
    │   │   ├── StockDAO.java
    │   │   ├── TransactionDAO.java
    │   │   ├── PortfolioDAO.java
    │   │   └── WatchlistDAO.java
    │   ├── service/
    │   │   ├── TradingEngine.java    # Interface
    │   │   ├── TradingService.java   # Buy/sell engine
    │   │   ├── AuthenticationService.java
    │   │   ├── MarketSimulatorService.java
    │   │   └── ExportService.java
    │   ├── ui/
    │   │   ├── LoginWindow.java
    │   │   ├── MainWindow.java
    │   │   ├── DashboardPanel.java
    │   │   ├── MarketPanel.java
    │   │   ├── PortfolioPanel.java
    │   │   ├── TransactionsPanel.java
    │   │   ├── WatchlistPanel.java
    │   │   └── AdminPanel.java
    │   └── utils/
    │       ├── FormatUtils.java
    │       └── ThemeManager.java
    └── resources/
        └── css/
            ├── base.css
            ├── dark-theme.css
            └── light-theme.css
```

---

## 🏗 Architecture

- **MVC Pattern** — Models, Service layer (controllers), UI panels (views)
- **OOP Principles** — Encapsulation, Inheritance (User → Admin roles), Polymorphism (TradingEngine interface), Abstraction
- **DAO Pattern** — Each entity has a dedicated Data Access Object
- **Singleton** — DatabaseManager manages a single JDBC connection
- **Observer Pattern** — JavaFX ObservableList + ListChangeListener for live updates
- **Thread Safety** — MarketSimulatorService runs on a daemon thread; all UI updates go through `Platform.runLater()`

---

## 📊 Database Tables

| Table | Purpose |
|---|---|
| `users` | Account credentials, balance, role |
| `stocks` | Stock symbols, live prices, sector info |
| `portfolios` | User holdings (shares owned, avg price) |
| `transactions` | Full audit trail of buys and sells |
| `watchlist` | User-pinned stocks |
| `price_history` | Price snapshots for future charting |

---

## 🔒 Security Notes

- Passwords stored as BCrypt hashes (cost factor 12)
- No plain-text passwords anywhere in the codebase
- SQL injection prevented via `PreparedStatement` throughout
- Input validation on all registration fields

---

## 🐛 Troubleshooting

**"Cannot connect to MySQL"**
→ Check MySQL is running and credentials in `DatabaseConfig.java` are correct

**"Class not found: com.mysql.cj.jdbc.Driver"**
→ Run `mvn clean install` to download the MySQL connector JAR

**"Module not found" on Java 17+**
→ Use the Maven JavaFX plugin: `mvn javafx:run`

**Blank screen on startup**
→ Ensure the SQL schema was imported and tables exist: `SHOW TABLES;` in MySQL

---

## 📜 License

MIT — free to use, modify, and distribute.
