# Ultra-Modern Premium Banking Management System 🏦✨

A fully functional, conceptual banking management system featuring a hyper-realistic, dark-mode cinematic interface with advanced administrative controls.

![Premium Dashboard Preview](static/images/card1.png) <!-- Update with actual screenshots if needed -->

## 🌟 Key Features

### 💎 Premium UI / UX
*   **Cinematic Dark Theme:** Deep navy `#050814` base coupled with floating radial gold gradients.
*   **Glassmorphism Engine:** Translucent interface panels with dynamic blurs and gold glowing shadows.
*   **Micro-Animations:** Levitating 3D card effects, smooth modal transitions, and holographic text overlays for a true fintech feel.

### 🛡️ End-to-End Banking Functionality
*   **Account Generation:** Open new Savings or Current accounts instantly with an initial deposit.
*   **Transactions:** Deposit, Withdraw, and Transfer between different accounts in real-time.
*   **Dynamic Balances:** Auto-updating dashboard metrics and full multi-page transactional statements.

### 👑 Advanced Admin Controls
*   **Role-Based Access:** Dual-authentication logic identifying `user` vs `admin` roles upon login.
*   **Account Freezing:** One-click functionality to temporarily suspend an account (disables deposits/withdrawals).
*   **Permanent Deletions:** Quickly purge spam or closed accounts securely from the database.
*   **Security Audit Logs:** In-built `Admin Logs` tracking every freeze and deletion action by timestamp and executor.

---

## 🛠️ Technology Stack
*   **Frontend:** Vanilla **HTML**, **CSS** (Grid/Flexbox/CSS Variables), and **JavaScript** (ES6+). Zero heavy frameworks.
*   **Backend:** Pure **Java 11+** using `com.sun.net.httpserver` to handle highly responsive REST API endpoints.
*   **Database:** A fast, persistent local `.txt` file parsing mechanism mimicking a NoSQL document store (CSV/JSON style parsing via `FileManager.java`).

---

## 🚀 Getting Started (Run Locally)

Since the project uses zero external dependencies, running it is incredibly straightforward!

### 1. Prerequisites
Ensure you have the JDK (Java Development Kit) installed. (Version 8+ works, 11+ recommended).

### 2. Compilation
Open your terminal in the root directory and compile the Java backend into a `bin/` folder.
```bash
# Windows (PowerShell)
mkdir -Force bin; Get-ChildItem -Path "src" -Filter "*.java" -Recurse | ForEach-Object { javac -cp src -d bin $_.FullName }

# Mac / Linux
mkdir -p bin && javac -cp src -d bin $(find src -name "*.java")
```

### 3. Star the Server
Launch the lightweight Java Web Server:
```bash
java -cp bin main.Main
# Or if you want to run the server directly:
# java -cp bin server.SimpleWebServer
```

The server will spin up on **Port 8080**.

### 4. Open the App
Visit `http://localhost:8080` in your web browser.

### Default Login Credentials:
*   **Admin Login:** Username: `admin` | Password: `admin123`
*   **User Login:** *(Create a new account on the landing page, then log in!)*

---

## 💡 Architecture & File Structure

```text
banking-management-system/
├── bin/                       # Compiled Java .class files
├── data/                      # Local persistent DB storage
│   ├── accounts.txt
│   ├── transactions.txt
│   └── admin_activity.txt     # Security audit trails
├── src/                       # Java Backend Source Code
│   ├── main/                  # Application entry point
│   ├── server/                # HTTP Server & API endpoint handling
│   ├── service/               # Core banking business logic
│   ├── model/                 # Data class definitions (BankAccount, etc)
│   └── utils/                 # File IO parsers (FileManager)
├── static/                    # Frontend UI Code
│   ├── index.html             # Main Single Page Application UI
│   ├── style.css              # Premium Glassmorphism styling
│   ├── app.js                 # Frontend API hooks and logic
│   └── images/                # Concept art and assets
└── README.md
```
