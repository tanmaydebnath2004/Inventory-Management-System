# 📦 Inventory Management System
### Java 17 · JavaFX 21 · MySQL 8 · HikariCP · MVC · File-Storage Fallback

---

## 🗂️ Project Structure

```
InventoryMS/
├── pom.xml
└── src/main/
    ├── java/com/inventory/
    │   ├── Main.java                        ← App entry point, DB init
    │   ├── model/
    │   │   ├── Product.java                 ← JavaBean (Serializable)
    │   │   └── User.java                    ← JavaBean (Serializable)
    │   ├── storage/
    │   │   ├── DatabaseConfig.java          ← Reads db.properties
    │   │   ├── DatabaseConnection.java      ← HikariCP pool manager
    │   │   ├── ProductDAO.java              ← ALL MySQL CRUD for products
    │   │   ├── UserDAO.java                 ← MySQL login + user ops
    │   │   ├── ProductRepository.java       ← Facade: MySQL OR file fallback
    │   │   └── FileStorageUtil.java         ← Serialization fallback
    │   ├── controller/
    │   │   ├── LoginController.java         ← MySQL auth / file auth
    │   │   ├── DashboardController.java
    │   │   ├── AddProductController.java
    │   │   ├── ViewProductsController.java
    │   │   ├── UpdateDeleteController.java
    │   │   └── LowStockController.java
    │   └── util/
    │       ├── NavigationManager.java
    │       ├── ValidationUtil.java
    │       └── AlertUtil.java
    └── resources/com/inventory/
        ├── db.properties                    ← Default DB config (edit this)
        ├── sql/
        │   └── inventory_ms_schema.sql      ← Complete MySQL schema
        ├── fxml/  (6 FXML pages)
        └── css/dark-theme.css
```

---

## 🗄️ MySQL Setup (Step-by-Step)

### Step 1 – Run the schema script
```bash
mysql -u root -p < src/main/resources/com/inventory/sql/inventory_ms_schema.sql
```
Or open **MySQL Workbench / DBeaver**, paste the file contents, and execute.

This creates:
- Database `inventory_ms`
- Tables: `users`, `categories`, `products`, `audit_log`
- Views: `v_products`, `v_low_stock`, `v_inventory_summary`
- Stored procedures: `sp_search_products`, `sp_dashboard_summary`
- 10 seed categories + 1 admin user + 10 sample products

### Step 2 – Configure the connection
Edit `src/main/resources/com/inventory/db.properties`:
```properties
db.url      = jdbc:mysql://localhost:3306/inventory_ms?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user     = root
db.password = your_password_here
db.driver   = com.mysql.cj.jdbc.Driver
```

**Or** (without rebuilding) create `~/.inventory_app/db.properties` with the same content — the app reads that file first.

### Step 3 – Run
```bash
cd InventoryMS
mvn javafx:run
```
Login with **admin / admin123**.

---

## 🔄 Dual-Storage Strategy

```
App starts
    │
    ├─► DatabaseConnection.initialize()
    │         │
    │   MySQL reachable? ──YES──► HikariCP pool opened
    │         │                   ProductRepository uses ProductDAO
    │         │                   Login uses UserDAO
    │         │
    │        NO
    │         │
    │         └──────────────────► Pool skipped (graceful)
    │                              ProductRepository uses FileStorageUtil
    │                              Login uses .dat file
    │
    └─► Login page shows:  🟢 Connected to MySQL
                      or   🟡 MySQL unavailable – using local file storage
```

Controllers call `ProductRepository.getInstance()` only — they never know which backend is active.

---

## 🗃️ Database Schema

### `users`
| Column | Type | Notes |
|---|---|---|
| id | INT AUTO_INCREMENT | PK |
| username | VARCHAR(50) | UNIQUE |
| password_hash | VARCHAR(255) | plain text for demo |
| role | ENUM('ADMIN','STAFF') | |
| created_at | DATETIME | auto |
| last_login | DATETIME | updated on login |

### `categories`
| Column | Type | Notes |
|---|---|---|
| id | INT AUTO_INCREMENT | PK |
| name | VARCHAR(100) | UNIQUE |

### `products`
| Column | Type | Notes |
|---|---|---|
| id | VARCHAR(20) | PK – user-assigned (e.g. PRD-001) |
| name | VARCHAR(100) | |
| category_id | INT | FK → categories |
| quantity | INT | ≥ 0 |
| price | DECIMAL(12,2) | ≥ 0 |
| low_stock_qty | INT | default 10 |
| created_at / updated_at | DATETIME | auto-managed |

### `audit_log`
| Column | Type | Notes |
|---|---|---|
| id | BIGINT | PK |
| action | ENUM | INSERT / UPDATE / DELETE |
| table_name | VARCHAR(50) | |
| record_id | VARCHAR(50) | affected row ID |
| changed_by | VARCHAR(50) | username |
| change_desc | TEXT | human summary |
| changed_at | DATETIME | auto |

### Views
| View | Purpose |
|---|---|
| `v_products` | Products joined with category name |
| `v_low_stock` | Filtered subset where qty < low_stock_qty |
| `v_inventory_summary` | Single-row dashboard aggregate |

---

## 📚 Viva Talking Points

| Topic | What to Say |
|---|---|
| **JDBC** | We use `PreparedStatement` everywhere to prevent SQL injection |
| **HikariCP** | Connection pool reuses connections instead of creating a new one per query |
| **DAO Pattern** | `ProductDAO` and `UserDAO` isolate all SQL from business logic |
| **Repository Pattern** | `ProductRepository` is the single facade; controllers don't know which backend runs |
| **Graceful Degradation** | If MySQL is down, the app automatically uses serialized file storage |
| **MVC** | FXML = View, *Controller.java = Controller, Model + DAO = Model layer |
| **JavaBeans** | `Product` and `User` have private fields, no-arg constructor, getters/setters |
| **Singleton** | `ProductRepository.getInstance()` ensures one data source app-wide |
| **Views** | `v_products` and `v_low_stock` keep SQL in the controller clean |
| **Audit log** | `audit_log` table provides traceability for all data changes |
