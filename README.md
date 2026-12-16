# File Sharing System

A Java desktop client–server file-sharing application built with **Java Swing**, **TCP Sockets**, and **MySQL (JDBC)**. It supports user authentication, multi-file uploads, file downloads, and concurrent client connections.

---

## Features

- **User Authentication**: Swing login screen backed by a MySQL `users` table using `PreparedStatement`.
- **Multi-File Upload**: Select and upload one or multiple files at once from the client UI (`JFileChooser`).
- **File Download**: Download stored files from the server into `client_downloads/`.
- **Multi-Threaded Server**: Handles up to 10 concurrent clients using a fixed thread pool (`Executors.newFixedThreadPool(10)`).
- **Binary Chunked Transfer**: Streams files in 4096-byte chunks over TCP (`DataInputStream` / `DataOutputStream`).

---

## Project Structure

| File / Folder | Description |
| :--- | :--- |
| `Server.java` | Multi-threaded TCP server listening on port `9999` (`Server` + `ClientHandler`). Stores and serves files from `server_storage/`. |
| `DBConnection.java` | Manages the MySQL JDBC connection and `authenticate(username, password)` query. |
| `LoginUI.java` | Client entry point (`main`). Displays the Swing login window and opens `ClientUI` on successful login. |
| `ClientUI.java` | Swing file-sharing dashboard that connects to `localhost:9999` for uploading and downloading files. |
| `lib/mysql-connector-j-9.2.0/` | Contains `mysql-connector-j-9.2.0.jar` for MySQL JDBC connectivity. |
| `server_storage/` | Directory where uploaded files are stored on the server. |
| `client_downloads/` | Directory where downloaded files are saved on the client. |

---

## How It Works

1. **Authentication (`LoginUI` → `DBConnection`)**:
   - The user enters a username and password in `LoginUI`.
   - `DBConnection.authenticate(...)` queries `SELECT * FROM users WHERE username = ? AND password = ?` on the `file_sharing` database.
   - On success, `LoginUI` closes and opens `ClientUI`.

2. **Socket Connection & Protocol (`ClientUI` ↔ `Server`)**:
   - `ClientUI` connects to `localhost` on port `9999`.
   - `Server` accepts connections and dispatches each client to a `ClientHandler` thread.
   - Commands sent over the socket:
     - `UPLOAD_MULTIPLE`: Sends the file count followed by each file's name and 4096-byte length-prefixed chunks, terminated by `-1`.
     - `UPLOAD`: Receives a single file into `server_storage/`.
     - `DOWNLOAD`: Requests a filename; the server streams the file from `server_storage/` in 4096-byte chunks terminated by `-1`.

---

## Prerequisites

- **Java Development Kit (JDK)** (e.g., JDK 17 or 21) with `javac` and `java` available on `PATH`.
- **MySQL Server** running on `localhost:3306`.

---

## Database Setup

Run the following SQL in MySQL (e.g., via MySQL Workbench or the `mysql` CLI):

```sql
CREATE DATABASE IF NOT EXISTS file_sharing;
USE file_sharing;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL
);

INSERT INTO users (username, password) VALUES ('admin', 'admin123');
```

Make sure `URL`, `USER`, and `PASSWORD` in `DBConnection.java` match your local MySQL configuration.

---

## How to Run

### 1. Compile
From the project root (`filesharingsystem`):

```powershell
javac -cp ".;lib\mysql-connector-j-9.2.0\mysql-connector-j-9.2.0.jar" *.java
```

### 2. Start the Server (Terminal 1)
Start the server **before** logging in with the client:

```powershell
java Server
```

Wait until you see `Server started...`.

### 3. Start the Client (Terminal 2)
Open a second terminal in the project root and run:

```powershell
java -cp ".;lib\mysql-connector-j-9.2.0\mysql-connector-j-9.2.0.jar" LoginUI
```

Log in with a valid user from your `users` table (e.g., `admin` / `admin123`) to open the file-sharing window.
