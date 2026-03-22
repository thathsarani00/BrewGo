# BrewGo Backend — Setup Guide

## Requirements

| Tool | Version | Download |
|------|---------|----------|
| JDK  | 11+     | https://adoptium.net |
| Maven | 3.8+   | https://maven.apache.org/download.cgi |
| Apache Tomcat | 9.x | https://tomcat.apache.org/download-90.cgi |
| MySQL | 8.0+   | https://dev.mysql.com/downloads/ |

---

## Step 1 — Database

Open MySQL and run:
```
mysql -u root -p < schema.sql
```
Or paste `schema.sql` contents into MySQL Workbench.

---

## Step 2 — Configure DB credentials

Edit `src/main/resources/db.properties`:
```
db.url=jdbc:mysql://localhost:3306/brewgo_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.username=root
db.password=YOUR_MYSQL_PASSWORD
```

---

## Step 3 — Firebase (optional for dev)

The server works **without Firebase** in dev mode — token verification is skipped automatically if the service account file is missing.

To enable real Firebase auth:
1. Go to Firebase Console → Project Settings → Service accounts
2. Click "Generate new private key" → download JSON
3. Rename it `firebase-service-account.json`
4. Place it in `src/main/resources/`

---

## Step 4 — Build

```bash
cd e:\BrewGo\backend
mvn clean package
```

Output WAR: `target/ROOT.war`

---

## Step 5 — Deploy to Tomcat

1. Copy `target/ROOT.war` to Tomcat's `webapps/` folder
2. Start Tomcat: `bin\startup.bat`
3. Server runs at `http://localhost:8080/`

---

## API Endpoints

| Method | URL | Auth |
|--------|-----|------|
| POST | /api/auth/register | No |
| POST | /api/auth/login | No |
| GET  | /api/categories | Bearer |
| GET  | /api/products?categoryId= | Bearer |
| GET  | /api/products/{id} | Bearer |
| POST | /api/orders | Bearer |
| GET  | /api/orders/{id} | Bearer |
| GET  | /api/orders/user/{userId} | Bearer |
| GET  | /api/tracking/{orderId} | Bearer |
| PUT  | /api/tracking/{orderId} | Bearer |

---

## Android Connection

The Android app uses `http://10.0.2.2:8080/` as the base URL (Android Emulator's alias for localhost). Make sure Tomcat is running on your PC before launching the emulator.

To switch from demo mode to real backend:
1. Set `DEMO_MODE = false` in `MockDataProvider.java`
2. Start the backend (Tomcat)
3. Rebuild the APK
