# BrewGo - Coffee Ordering & Delivery Platform

## Project Report

---

## 1. Introduction

### 1.1 Project Overview

**BrewGo** is a full-stack coffee ordering and delivery management platform designed for a Sri Lankan coffee shop. The system enables customers to browse a menu, place orders, make payments, and track their deliveries in real time. Shop administrators can manage products, categories, orders, and riders through a dedicated web-based admin panel.

### 1.2 Problem Statement

Traditional coffee shops rely on manual order-taking, phone-based ordering, and cash-only transactions. This leads to:
- Long wait times and order errors
- No real-time delivery tracking for customers
- Inefficient order and rider management
- Limited payment options

### 1.3 Proposed Solution

BrewGo provides a digital ordering ecosystem consisting of three interconnected components:
1. **Android Mobile App** — For customers to browse, order, pay, and track deliveries
2. **Java Servlet Backend** — RESTful API server handling business logic, authentication, and data persistence
3. **React Admin Panel** — Web dashboard for shop owners to manage operations

### 1.4 Objectives

- Allow customers to place coffee orders via a mobile app
- Provide multiple payment options including online (PayHere) and Cash on Delivery
- Enable real-time rider tracking using Google Maps
- Give administrators a web-based panel for order and product management
- Implement secure authentication using Firebase
- Containerize the entire backend infrastructure using Docker

---

## 2. System Architecture

### 2.1 High-Level Architecture

```
┌─────────────────┐     HTTPS/REST      ┌──────────────────────┐
│                 │ ──────────────────→ │                      │
│  Android App    │                     │   Java Servlet API   │
│  (Customer)     │ ←────────────────── │   (Tomcat 9.0)       │
│                 │     JSON Response   │                      │
└─────────────────┘                     │   Port: 8080         │
                                        │                      │
┌─────────────────┐     HTTPS/REST      │   ┌──────────────┐   │
│                 │ ──────────────────→ │   │ Firebase     │   │
│  Admin Panel    │                     │   │ Admin SDK    │   │
│  (React/Vite)   │ ←────────────────── │   └──────────────┘   │
│                 │     JSON Response   │                      │
│  Port: 3000     │                     └──────────┬───────────┘
└─────────────────┘                                │
                                                   │ JDBC
┌─────────────────┐                     ┌──────────▼───────────┐
│  Firebase       │                     │                      │
│  (Auth, FCM,    │                     │   MySQL 8.0          │
│   Storage)      │                     │   Database            │
│                 │                     │   Port: 3306          │
└─────────────────┘                     └──────────────────────┘

┌─────────────────┐
│  PayHere        │
│  Payment        │
│  Gateway        │
└─────────────────┘

┌─────────────────┐
│  Google Maps    │
│  SDK & APIs     │
└─────────────────┘
```

### 2.2 Technology Stack

| Layer | Technology | Version |
|-------|-----------|---------|
| **Mobile App** | Android (Java) | SDK 34, Java 17 |
| **Backend API** | Java Servlets | Servlet API 4.0.1 |
| **Application Server** | Apache Tomcat | 9.0 (JDK 11) |
| **Database** | MySQL | 8.0 |
| **Admin Panel** | React | 18.3 |
| **Build Tool (Admin)** | Vite | 5.2 |
| **Authentication** | Firebase Auth | BOM 33.1.0 |
| **Push Notifications** | Firebase Cloud Messaging | (via BOM) |
| **Payment Gateway** | PayHere (Sri Lanka) | REST API |
| **Maps & Location** | Google Maps SDK | 19.0.0 |
| **HTTP Client (Android)** | Retrofit 2 + OkHttp 3 | 2.11 / 4.12 |
| **HTTP Client (Admin)** | Axios | 1.6.8 |
| **Image Loading** | Glide | 4.16 |
| **JSON Processing** | Gson | 2.10.1 |
| **Containerization** | Docker Compose | Multi-service |
| **Web Server (Admin)** | Nginx | 1.27 |

### 2.3 Design Pattern

The backend follows a **3-tier architecture**:
- **Presentation Layer** — Servlets handle HTTP requests/responses
- **Business Logic Layer** — DAO classes encapsulate database operations
- **Data Layer** — MySQL database with normalized schema

The Android app uses the **MVC (Model-View-Controller)** pattern:
- **Model** — Java POJOs mapped to API JSON
- **View** — XML layouts with ViewBinding
- **Controller** — Activities and Fragments handling user interaction

---

## 3. Database Design

### 3.1 Entity Relationship Diagram

```
┌──────────┐       ┌──────────────┐       ┌──────────┐
│  users   │       │   orders     │       │ products │
│──────────│       │──────────────│       │──────────│
│ user_id  │──┐    │ order_id     │   ┌──│product_id│
│ firebase │  │    │ users_user_id│◄──┘  │ name     │
│ _uid     │  └──►│ total_amount │       │ price    │
│ name     │       │ status       │       │ image_url│
│ email    │       │ order_type   │       │category  │
│ phone    │       │ delivery_addr│       │ _id (FK) │
│ role     │       │ created_at   │       └────┬─────┘
└──────────┘       └──────┬───────┘            │
                          │                    │
              ┌───────────┼──────────┐         │
              │           │          │         │
      ┌───────▼──┐  ┌─────▼────┐ ┌──▼─────────▼──┐
      │ payments │  │ delivery │ │  order_items   │
      │──────────│  │──────────│ │───────────────│
      │payment_id│  │delivery  │ │order_item_id  │
      │order_id  │  │ _id      │ │orders_order_id│
      │method    │  │order_id  │ │products_prod  │
      │status    │  │rider_id  │ │ _id           │
      │payhere_id│  │latitude  │ │quantity       │
      └──────────┘  │longitude │ │price          │
                    │status    │ └───────────────┘
                    └────┬─────┘
                         │
                  ┌──────▼─────┐    ┌───────────┐
                  │  riders    │    │ categories│
                  │────────────│    │───────────│
                  │ rider_id   │    │category_id│
                  │ rider_name │    │ name      │
                  │ status     │    │description│
                  │ vehicle_no │    └───────────┘
                  │ phone      │
                  └────────────┘    ┌───────────┐
                                    │ inventory │
                                    │───────────│
                                    │ inv_id    │
                                    │ qty_avail │
                                    │product_id │
                                    └───────────┘
```

### 3.2 Table Definitions

#### 3.2.1 users
| Column | Type | Constraints |
|--------|------|-------------|
| user_id | INT | PRIMARY KEY, AUTO_INCREMENT |
| firebase_uid | VARCHAR(128) | UNIQUE, NOT NULL |
| name | VARCHAR(100) | |
| email | VARCHAR(100) | |
| phone | VARCHAR(20) | |
| address | TEXT | |
| role | ENUM('CUSTOMER','ADMIN','RIDER') | DEFAULT 'CUSTOMER' |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |

#### 3.2.2 categories
| Column | Type | Constraints |
|--------|------|-------------|
| category_id | INT | PRIMARY KEY, AUTO_INCREMENT |
| category_name | VARCHAR(100) | NOT NULL |
| description | TEXT | |

#### 3.2.3 products
| Column | Type | Constraints |
|--------|------|-------------|
| product_id | INT | PRIMARY KEY, AUTO_INCREMENT |
| categories_category_id | INT | FK → categories, NOT NULL |
| name | VARCHAR(100) | NOT NULL |
| description | TEXT | |
| price | DECIMAL(10,2) | NOT NULL |
| image_url | VARCHAR(500) | |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |

#### 3.2.4 inventory
| Column | Type | Constraints |
|--------|------|-------------|
| inventory_id | INT | PRIMARY KEY, AUTO_INCREMENT |
| quantity_available | INT | NOT NULL, DEFAULT 0 |
| last_updated | TIMESTAMP | AUTO-UPDATED |
| products_product_id | INT | FK → products, UNIQUE |

#### 3.2.5 orders
| Column | Type | Constraints |
|--------|------|-------------|
| order_id | INT | PRIMARY KEY, AUTO_INCREMENT |
| users_user_id | INT | FK → users, NOT NULL |
| total_amount | DECIMAL(10,2) | NOT NULL |
| status | ENUM('PENDING','CONFIRMED','PREPARING','READY','OUT_FOR_DELIVERY','DELIVERED','CANCELLED') | DEFAULT 'PENDING' |
| order_type | ENUM('PICKUP','DELIVERY') | DEFAULT 'DELIVERY' |
| delivery_address | TEXT | |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |

#### 3.2.6 order_items
| Column | Type | Constraints |
|--------|------|-------------|
| order_item_id | INT | PRIMARY KEY, AUTO_INCREMENT |
| orders_order_id | INT | FK → orders, ON DELETE CASCADE |
| products_product_id | INT | FK → products |
| quantity | INT | NOT NULL |
| price | DECIMAL(10,2) | NOT NULL |

#### 3.2.7 payments
| Column | Type | Constraints |
|--------|------|-------------|
| payment_id | INT | PRIMARY KEY, AUTO_INCREMENT |
| orders_order_id | INT | FK → orders, UNIQUE, ON DELETE CASCADE |
| payment_method | ENUM('CASH','CARD','COD','PAYHERE') | DEFAULT 'COD' |
| payment_status | ENUM('PENDING','PAID','FAILED','REFUNDED') | DEFAULT 'PENDING' |
| payhere_payment_id | VARCHAR(100) | NULL |
| paid_at | TIMESTAMP | NULL |

#### 3.2.8 riders
| Column | Type | Constraints |
|--------|------|-------------|
| rider_id | INT | PRIMARY KEY, AUTO_INCREMENT |
| rider_name | VARCHAR(100) | NOT NULL |
| current_status | VARCHAR(50) | DEFAULT 'AVAILABLE' |
| vehicle_number | VARCHAR(50) | |
| phone | VARCHAR(20) | |
| users_user_id | INT | FK → users, NULL |

#### 3.2.9 delivery
| Column | Type | Constraints |
|--------|------|-------------|
| delivery_id | INT | PRIMARY KEY, AUTO_INCREMENT |
| orders_order_id | INT | FK → orders, UNIQUE, ON DELETE CASCADE |
| riders_rider_id | INT | FK → riders |
| rider_name | VARCHAR(100) | |
| latitude | DECIMAL(10,8) | NOT NULL, DEFAULT 0 |
| longitude | DECIMAL(11,8) | NOT NULL, DEFAULT 0 |
| delivery_status | ENUM('ASSIGNED','PICKED_UP','DELIVERED') | DEFAULT 'ASSIGNED' |

---

## 4. Backend API

### 4.1 API Endpoints

All endpoints are prefixed with the base URL (e.g., `http://localhost:8080/`).

#### 4.1.1 Authentication

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/auth/register` | Register new user with Firebase UID | No |
| POST | `/api/auth/login` | Login / upsert user | No |

#### 4.1.2 Categories

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/categories` | List all categories | Yes |
| GET | `/api/categories/{id}` | Get category by ID | Yes |
| POST | `/api/categories` | Create new category | Yes |
| PUT | `/api/categories/{id}` | Update category | Yes |
| DELETE | `/api/categories/{id}` | Delete category | Yes |

#### 4.1.3 Products

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/products` | List products (optional `?category=ID` filter) | Yes |
| GET | `/api/products/{id}` | Get product by ID | Yes |
| POST | `/api/products` | Create new product | Yes |
| PUT | `/api/products/{id}` | Update product | Yes |
| DELETE | `/api/products/{id}` | Delete product | Yes |

#### 4.1.4 Orders

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/orders` | List all orders | Yes |
| GET | `/api/orders/{id}` | Get order by ID | Yes |
| GET | `/api/orders/user/{userId}` | Get user's orders | Yes |
| POST | `/api/orders` | Place new order | Yes |
| PUT | `/api/orders/{id}` | Update order/payment status | Yes |

#### 4.1.5 Payments

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/payments/{orderId}` | Get payment by order ID | Yes |
| PUT | `/api/payments/{orderId}` | Update payment status | Yes |

#### 4.1.6 PayHere Integration

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/payhere/hash` | Generate PayHere payment hash | Yes |
| POST | `/api/payhere/notify` | PayHere server callback (IPN) | No |

#### 4.1.7 Riders

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/riders` | List all riders | Yes |
| GET | `/api/riders/{id}` | Get rider by ID | Yes |
| POST | `/api/riders` | Create new rider | Yes |
| PUT | `/api/riders/{id}` | Update rider status | Yes |
| DELETE | `/api/riders/{id}` | Delete rider | Yes |

#### 4.1.8 Delivery Tracking

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/delivery/{orderId}` | Get rider location for order | Yes |
| POST | `/api/delivery` | Create delivery assignment | Yes |
| PUT | `/api/delivery/{orderId}` | Update rider location & status | Yes |

### 4.2 Authentication & Security

- **Firebase Authentication** — All API requests (except `/api/auth/*` and `/api/payhere/notify`) require a valid Firebase ID token in the `Authorization: Bearer <token>` header.
- **AuthFilter** — A servlet filter intercepts all `/api/*` requests, verifies the Firebase token using the Firebase Admin SDK, and extracts the user's UID.
- **CorsFilter** — Handles Cross-Origin Resource Sharing (CORS) headers for the admin panel's browser-based requests.
- **PayHere Hash Verification** — Payment callbacks are validated using MD5-based HMAC signatures to prevent tampering.

### 4.3 Backend Class Structure

```
com.brewgo/
├── servlet/
│   ├── HomeServlet.java           # Health check
│   ├── RegisterServlet.java       # User registration
│   ├── LoginServlet.java          # User login
│   ├── CategoryServlet.java       # Category CRUD
│   ├── ProductServlet.java        # Product CRUD
│   ├── OrderServlet.java          # Order management
│   ├── PaymentServlet.java        # Payment queries
│   ├── PayHereHashServlet.java    # PayHere hash generation
│   ├── PayHereNotifyServlet.java  # PayHere callbacks
│   ├── RiderServlet.java          # Rider management
│   └── TrackingServlet.java       # Delivery tracking
├── dao/
│   ├── UserDao.java               # User database ops
│   ├── CategoryDao.java           # Category database ops
│   ├── ProductDao.java            # Product database ops
│   ├── OrderDao.java              # Order database ops
│   ├── PaymentDao.java            # Payment database ops
│   ├── RiderDao.java              # Rider database ops
│   └── TrackingDao.java           # Tracking database ops
├── model/
│   ├── User.java
│   ├── Category.java
│   ├── Product.java
│   ├── Order.java
│   ├── OrderItem.java
│   ├── Payment.java
│   ├── Rider.java
│   └── TrackingLocation.java
├── filter/
│   ├── AuthFilter.java            # Firebase token validation
│   └── CorsFilter.java            # CORS headers
└── util/
    ├── DatabaseUtil.java           # MySQL connection pool
    ├── FirebaseUtil.java           # Firebase Admin SDK init
    ├── JsonUtil.java               # Gson JSON utilities
    └── PayHereUtil.java            # PayHere hash/signature
```

---

## 5. Android Mobile Application

### 5.1 Features

| Feature | Description |
|---------|-------------|
| **User Authentication** | Email/password registration and login via Firebase Auth |
| **Product Browsing** | Browse coffee products by category with image loading |
| **Shopping Cart** | Local SQLite-backed cart with quantity management |
| **Order Placement** | Checkout with delivery type selection (Pickup/Delivery) |
| **Online Payment** | PayHere payment gateway integration via WebView |
| **Cash on Delivery** | Support for COD payment option |
| **Order Tracking** | Real-time order status updates (Pending → Preparing → Ready → Delivered) |
| **Delivery Tracking** | Live rider location on Google Maps with ETA calculation |
| **Push Notifications** | Firebase Cloud Messaging for order status updates |
| **Profile Management** | View and manage user profile information |

### 5.2 Application Structure

```
com.brewgo/
├── activity/
│   ├── SplashActivity.java         # App launcher, auth check
│   ├── LoginActivity.java          # Firebase login
│   ├── RegisterActivity.java       # Firebase registration
│   ├── MainActivity.java           # Home with bottom navigation
│   ├── ProductDetailActivity.java  # Product detail & add to cart
│   ├── CheckoutActivity.java       # Cart review & checkout
│   ├── PaymentActivity.java        # Payment method selection
│   ├── PayHereWebActivity.java     # PayHere WebView checkout
│   ├── OrderStatusActivity.java    # Order progress stepper
│   ├── DeliveryTrackingActivity.java  # Customer live map tracking
│   ├── RiderTrackingActivity.java  # Rider location uploader
│   └── ProfileActivity.java       # User profile settings
├── fragment/
│   ├── HomeFragment.java           # Product grid with categories
│   ├── CartFragment.java           # Shopping cart
│   ├── OrdersFragment.java         # Order history
│   └── ProfileFragment.java       # Profile overview
├── adapter/
│   ├── ProductAdapter.java         # Product grid RecyclerView
│   ├── CategoryAdapter.java        # Category filter tabs
│   ├── CartAdapter.java            # Cart items list
│   └── OrderAdapter.java          # Orders list
├── model/
│   ├── User.java
│   ├── Product.java
│   ├── Category.java
│   ├── Order.java
│   ├── OrderItem.java
│   ├── CartItem.java
│   └── TrackingLocation.java
├── network/
│   ├── ApiService.java             # Retrofit API interface
│   └── ApiClient.java             # Retrofit client with auth
├── database/
│   ├── BrewGoDatabase.java         # SQLite helper
│   └── CartDao.java               # Cart CRUD operations
├── service/
│   └── BrewGoFirebaseMessagingService.java  # FCM handler
└── util/
    ├── Constants.java              # App-wide constants
    ├── SharedPrefManager.java      # SharedPreferences wrapper
    └── MockDataProvider.java       # Demo mode data
```

### 5.3 Screen Flow

```
SplashActivity
    │
    ├── [Not Logged In] → LoginActivity → RegisterActivity
    │                                          │
    │                                          ▼
    └── [Logged In] ──→ MainActivity
                            │
                    ┌───────┼───────────┬──────────────┐
                    ▼       ▼           ▼              ▼
                HomeFragment  CartFragment  OrdersFragment  ProfileFragment
                    │           │               │              │
                    ▼           ▼               ▼              ▼
              ProductDetail  Checkout    OrderStatus     ProfileActivity
                    │           │               │
                    ▼           ▼               ▼
               [Add to Cart]  Payment    DeliveryTracking
                                │          (Google Maps)
                                ▼
                          PayHereWeb
                          (WebView)
```

### 5.4 Key Implementation Details

#### 5.4.1 Network Layer (Retrofit)
- **ApiClient** creates a singleton Retrofit instance with OkHttp interceptor that injects `Authorization: Bearer <token>` on every request
- **ApiService** defines all REST endpoints as annotated Java interface methods
- Base URL configured in `Constants.java`
- 15-second timeout for connect, read, and write operations

#### 5.4.2 Local Database (SQLite)
- `BrewGoDatabase` extends `SQLiteOpenHelper` managing `brewgo.db`
- Single table `cart_items` stores products added to cart locally
- `CartDao` provides UPSERT, delete, clear, and getAll operations
- Cart persists across app restarts without network dependency

#### 5.4.3 Google Maps Integration
- `DeliveryTrackingActivity` implements `OnMapReadyCallback`
- Polls rider location every 8 seconds via REST API
- Smooth marker animation using `ValueAnimator` with `LinearInterpolator`
- Destination marker via reverse geocoding of delivery address
- Route polyline drawn between rider and destination
- ETA calculated based on distance at 25 km/h city speed
- Custom coffee-themed map style via JSON raw resource

#### 5.4.4 Firebase Integration
- **Authentication** — Email/password sign-in with automatic token management
- **Cloud Messaging** — `BrewGoFirebaseMessagingService` handles incoming push notifications; creates notification channel `brewgo_orders` for order updates
- **Cloud Storage** — Used for product image storage

#### 5.4.5 PayHere Payment Flow
1. User selects PayHere payment in `PaymentActivity`
2. App requests payment hash from backend (`/api/payhere/hash`)
3. `PayHereWebActivity` opens PayHere checkout URL in a WebView
4. User completes payment on PayHere's hosted page
5. PayHere sends server-to-server callback to `/api/payhere/notify`
6. Backend verifies MD5 signature and updates payment status

### 5.5 Android Dependencies

| Library | Version | Purpose |
|---------|---------|---------|
| AndroidX AppCompat | 1.7.0 | Backward-compatible activity support |
| Material Components | 1.12.0 | Material Design UI components |
| ConstraintLayout | 2.1.4 | Flexible layout manager |
| RecyclerView | 1.3.2 | Efficient scrolling lists |
| CardView | 1.0.0 | Card-style containers |
| Navigation | 2.7.7 | Fragment navigation |
| Lifecycle | 2.6.2 | Lifecycle-aware components |
| Firebase BoM | 33.1.0 | Firebase version management |
| Firebase Auth | (via BoM) | User authentication |
| Firebase Messaging | (via BoM) | Push notifications |
| Firebase Storage | (via BoM) | Cloud file storage |
| Play Services Auth | 21.2.0 | Google sign-in |
| Play Services Maps | 19.0.0 | Google Maps display |
| Play Services Location | 21.3.0 | GPS location services |
| Retrofit | 2.11.0 | Type-safe REST client |
| Gson Converter | 2.11.0 | JSON ↔ Java conversion |
| OkHttp | 4.12.0 | HTTP engine with interceptors |
| OkHttp Logging | 4.12.0 | Network request logging |
| Glide | 4.16.0 | Image loading & caching |
| SwipeRefreshLayout | 1.1.0 | Pull-to-refresh UI |

### 5.6 Build Configuration

| Property | Value |
|----------|-------|
| Compile SDK | 34 |
| Target SDK | 34 |
| Min SDK | 24 (Android 7.0) |
| Java Version | 17 |
| Namespace | com.brewgo |
| Build System | Gradle 8.13.2 |
| View Binding | Enabled |
| Google Services Plugin | 4.4.2 |

---

## 6. Admin Panel (Web Application)

### 6.1 Features

| Feature | Description |
|---------|-------------|
| **Dashboard** | Revenue statistics, order counts, product/category totals, recent orders |
| **Order Management** | View all orders, filter by status, update order status |
| **Product Management** | CRUD operations for products with category assignment |
| **Category Management** | CRUD operations for product categories |
| **Rider Management** | Add/remove riders, update availability status |
| **Delivery Assignment** | Assign riders to delivery orders |
| **Authentication** | Firebase email/password login for admin users |

### 6.2 Application Structure

```
admin-panel/src/
├── App.jsx              # Router configuration & auth guard
├── main.jsx             # React entry point
├── firebase.js          # Firebase initialization
├── index.css            # Global styles
├── api/
│   └── api.js           # Axios-based API service with Bearer auth
├── components/
│   ├── Layout.jsx       # Page wrapper (sidebar + topbar + content)
│   ├── Sidebar.jsx      # Navigation menu
│   └── Topbar.jsx       # User info & logout button
└── pages/
    ├── Dashboard.jsx    # Statistics & recent orders
    ├── Orders.jsx       # Order management table
    ├── Products.jsx     # Product CRUD interface
    ├── Categories.jsx   # Category CRUD interface
    ├── Riders.jsx       # Rider management
    └── Login.jsx        # Admin login form
```

### 6.3 Routes

| Path | Component | Access |
|------|-----------|--------|
| `/login` | Login | Public (redirects if authenticated) |
| `/` | Dashboard | Protected (requires Firebase auth) |
| `/orders` | Orders | Protected |
| `/products` | Products | Protected |
| `/categories` | Categories | Protected |
| `/riders` | Riders | Protected |

### 6.4 API Integration

The admin panel communicates with the backend using Axios with automatic Firebase token injection:

```javascript
// Every request includes: Authorization: Bearer <firebase_token>
const authHeaders = async () => {
    const token = await auth.currentUser.getIdToken();
    return { Authorization: `Bearer ${token}` };
};
```

### 6.5 Admin Panel Dependencies

| Library | Version | Purpose |
|---------|---------|---------|
| React | 18.3.1 | UI rendering framework |
| React DOM | 18.3.1 | Browser DOM rendering |
| React Router DOM | 6.22.3 | Client-side routing |
| Axios | 1.6.8 | HTTP client for API calls |
| Firebase | 10.8.1 | Authentication SDK |
| Vite | 5.2.0 | Development server & bundler |

---

## 7. DevOps & Deployment

### 7.1 Docker Compose Architecture

The entire backend infrastructure is containerized using Docker Compose with three services:

```yaml
Services:
  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐
  │   MySQL 8.0 │    │  Tomcat 9.0 │    │ Nginx 1.27  │
  │             │◄───│             │    │             │
  │  Port: 3306 │    │  Port: 8080 │    │  Port: 3000 │
  │  brewgo_db  │    │  Backend    │    │ Admin Panel │
  └─────────────┘    └─────────────┘    └─────────────┘
        ▲                   │
        │    Health Check   │
        └───────────────────┘
```

### 7.2 Service Configuration

#### 7.2.1 Database Service (`db`)
- **Image:** mysql:8.0
- **Database:** brewgo_db
- **Credentials:** brewgo / brewgo123
- **Volume:** Persistent `mysql_data` volume
- **Init Script:** `schema.sql` mounted to `/docker-entrypoint-initdb.d/`
- **Health Check:** `mysqladmin ping` every 10 seconds

#### 7.2.2 Backend Service (`backend`)
- **Build:** Multi-stage Dockerfile (Maven build → Tomcat runtime)
- **Depends On:** Database (waits for healthy state)
- **Environment Variables:**
  - `DB_URL` — JDBC connection string
  - `DB_USERNAME` / `DB_PASSWORD` — Database credentials
  - `PAYHERE_MERCHANT_ID` / `PAYHERE_MERCHANT_SECRET` — Payment gateway credentials

#### 7.2.3 Admin Panel Service (`admin-panel`)
- **Build:** Multi-stage Dockerfile (Node.js build → Nginx serve)
- **Depends On:** Backend service
- **Routing:** Nginx handles SPA routing (all paths → index.html)

### 7.3 Build Commands

```bash
# Start all services
docker compose up -d --build

# Rebuild specific service
docker compose up -d --build backend

# View logs
docker compose logs -f backend

# Stop all services
docker compose down
```

---

## 8. Security Implementation

### 8.1 Authentication Flow

```
┌──────────┐     Firebase Auth      ┌───────────┐
│  Client  │ ──────────────────────→│  Firebase  │
│  (App /  │     Login/Register     │  Server    │
│  Admin)  │ ←──────────────────────│           │
│          │     ID Token (JWT)     └───────────┘
│          │
│          │     API Request +
│          │     Bearer Token        ┌───────────┐
│          │ ──────────────────────→│  Backend   │
│          │                        │ AuthFilter │
│          │                        │     ↓      │
│          │     Verify Token       │ Firebase   │
│          │                        │ Admin SDK  │
│          │ ←──────────────────────│     ↓      │
│          │     JSON Response      │  Servlet   │
└──────────┘                        └───────────┘
```

### 8.2 Security Measures

| Measure | Implementation |
|---------|---------------|
| **Token-based Auth** | Firebase JWT tokens verified on every API request via AuthFilter |
| **CORS Protection** | CorsFilter restricts cross-origin requests |
| **Payment Security** | PayHere hash verification using MD5 HMAC signatures |
| **SQL Injection Prevention** | PreparedStatements used in all DAO classes |
| **Input Validation** | Request body parsing with null checks and type validation |
| **Credential Management** | Sensitive keys stored in environment variables, not in code |
| **HTTPS Ready** | Backend supports reverse proxy with SSL termination |

---

## 9. Key Workflows

### 9.1 Order Placement Flow

```
1. Customer browses products in HomeFragment
2. Adds items to local SQLite cart
3. Opens CheckoutActivity to review cart
4. Selects order type (Pickup / Delivery)
5. If delivery: enters address (reverse geocoded)
6. Selects payment method
7. If PayHere: → PayHereWebActivity (WebView checkout)
   If COD: → Direct order placement
8. POST /api/orders creates order + items + payment records
9. Backend deducts inventory quantities
10. Order confirmation shown in OrderStatusActivity
```

### 9.2 Delivery Tracking Flow

```
1. Admin assigns rider to order via Admin Panel
2. POST /api/delivery creates delivery record
3. RiderTrackingActivity uploads GPS coordinates periodically
4. PUT /api/delivery/{orderId} updates lat/lng in database
5. Customer opens DeliveryTrackingActivity
6. GET /api/delivery/{orderId} polled every 8 seconds
7. Rider marker animated smoothly on Google Maps
8. Route polyline drawn to destination
9. ETA calculated and displayed
10. When status = DELIVERED, tracking stops
```

### 9.3 Payment Processing Flow (PayHere)

```
1. App sends order details to POST /api/payhere/hash
2. Backend generates MD5 hash: md5(merchant_id + order_id + amount + currency + secret)
3. App opens PayHere checkout URL with hash in WebView
4. Customer completes card payment on PayHere
5. PayHere sends callback to POST /api/payhere/notify
6. Backend verifies callback signature
7. If status_code = 2 (success): payment marked as PAID
8. If status_code = -1 (cancelled): payment marked as FAILED
```

---

## 10. Testing

### 10.1 Testing Approach

| Type | Implementation |
|------|---------------|
| **API Testing** | REST endpoints tested via Postman/curl |
| **Android UI Testing** | Manual testing on physical devices |
| **Database Testing** | SQL queries verified via MySQL Workbench |
| **Integration Testing** | End-to-end flow testing (order → payment → tracking) |
| **Payment Testing** | PayHere sandbox environment for test transactions |

### 10.2 Test Environment

- **Android Device:** Physical Android device (minimum SDK 24)
- **Backend:** Docker containers on local machine
- **Database:** MySQL 8.0 container with sample data
- **Network:** Local network (192.168.x.x) for device-to-server communication

---

## 11. Sample Data

The database is pre-seeded with the following data:

### 11.1 Categories (4 items)
| ID | Name | Description |
|----|------|-------------|
| 1 | Hot Coffee | Freshly brewed hot coffee |
| 2 | Cold Brew | Chilled cold brews |
| 3 | Snacks | Light bites |
| 4 | Specialty | Signature drinks |

### 11.2 Products (10 items)
| ID | Category | Name | Price (LKR) |
|----|----------|------|-------------|
| 1 | Hot Coffee | Espresso | 280.00 |
| 2 | Hot Coffee | Cappuccino | 320.00 |
| 3 | Hot Coffee | Latte | 350.00 |
| 4 | Hot Coffee | Americano | 300.00 |
| 5 | Cold Brew | Cold Brew | 380.00 |
| 6 | Cold Brew | Iced Latte | 380.00 |
| 7 | Snacks | Croissant | 250.00 |
| 8 | Snacks | Chocolate Muffin | 280.00 |
| 9 | Specialty | Caramel Macchiato | 420.00 |
| 10 | Specialty | Mocha | 400.00 |

---

## 12. Conclusion

### 12.1 Achievements

- Built a complete three-tier coffee ordering platform from scratch
- Implemented secure Firebase-based authentication across all components
- Integrated PayHere payment gateway for online transactions (Sri Lankan market)
- Developed real-time delivery tracking with Google Maps and smooth animations
- Containerized the entire backend infrastructure with Docker Compose
- Created a responsive admin panel for shop management

### 12.2 Future Enhancements

- Push notification integration for order status updates to customers
- Rider-side mobile app for delivery management
- Product reviews and ratings system
- Loyalty points and coupon code support
- Order scheduling for specific time slots
- Multiple branch support
- Analytics dashboard with sales trends and popular items
- Dark mode support for the Android app

---

## Appendix A: Project File Structure

```
BrewGo/
├── docker-compose.yml
│
├── backend/                          # Java Servlet Backend
│   ├── Dockerfile
│   ├── pom.xml
│   ├── schema.sql
│   └── src/main/
│       ├── java/com/brewgo/
│       │   ├── servlet/     (11 servlets)
│       │   ├── dao/         (7 DAOs)
│       │   ├── model/       (8 models)
│       │   ├── filter/      (2 filters)
│       │   └── util/        (4 utilities)
│       ├── resources/
│       │   ├── db.properties
│       │   └── firebase-service-account.json
│       └── webapp/WEB-INF/
│           └── web.xml
│
├── android/                          # Android Mobile App
│   └── app/
│       ├── build.gradle
│       ├── google-services.json
│       └── src/main/
│           ├── java/com/brewgo/
│           │   ├── activity/    (12 activities)
│           │   ├── fragment/    (4 fragments)
│           │   ├── adapter/     (4 adapters)
│           │   ├── model/       (7 models)
│           │   ├── network/     (2 classes)
│           │   ├── database/    (2 classes)
│           │   ├── service/     (1 FCM service)
│           │   └── util/        (3 utilities)
│           ├── res/
│           │   ├── layout/      (XML layouts)
│           │   ├── drawable/    (Vector icons & shapes)
│           │   ├── menu/        (Bottom nav menu)
│           │   ├── values/      (Colors, strings, themes)
│           │   └── raw/         (Map style JSON)
│           └── AndroidManifest.xml
│
└── admin-panel/                      # React Admin Panel
    ├── Dockerfile
    ├── nginx.conf
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── App.jsx
        ├── firebase.js
        ├── api/api.js
        ├── components/  (3 components)
        └── pages/       (6 pages)
```

---

## Appendix B: Component Summary

| Category | Count | Details |
|----------|-------|---------|
| **Backend Servlets** | 11 | Auth (2), CRUD (5), Payment (2), Riders (1), Tracking (1) |
| **Backend DAOs** | 7 | User, Category, Product, Order, Payment, Rider, Tracking |
| **Backend Models** | 8 | User, Category, Product, Order, OrderItem, Payment, Rider, TrackingLocation |
| **Backend Filters** | 2 | AuthFilter (Firebase), CorsFilter |
| **Backend Utilities** | 4 | Database, Firebase, JSON, PayHere |
| **Database Tables** | 9 | users, categories, products, inventory, orders, order_items, payments, riders, delivery |
| **Android Activities** | 12 | Splash, Login, Register, Main, ProductDetail, Checkout, Payment, PayHereWeb, OrderStatus, DeliveryTracking, RiderTracking, Profile |
| **Android Fragments** | 4 | Home, Cart, Orders, Profile |
| **Android Adapters** | 4 | Product, Category, Cart, Order |
| **Android Models** | 7 | User, Product, Category, Order, OrderItem, CartItem, TrackingLocation |
| **Admin Pages** | 6 | Dashboard, Orders, Products, Categories, Riders, Login |
| **Admin Components** | 3 | Layout, Sidebar, Topbar |
| **REST API Endpoints** | 25+ | Authentication, CRUD, Payment, Tracking |
| **Docker Services** | 3 | MySQL, Tomcat Backend, Nginx Admin |

---

*Report prepared for BrewGo Coffee Ordering & Delivery Platform*
*Version 1.0 — March 2026*
