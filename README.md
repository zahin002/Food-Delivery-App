# 🍔 FoodExpress — Food Delivery Application

> A JavaFX-based food delivery app with JSON storage, layered OOP architecture, and a JAX-WS WSDL web service API.

Built as a course project for **SWE 4302 — Object Oriented Concepts Lab**, this application simulates a complete food delivery platform with both customer-facing and restaurant management features.

---

## 📋 Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
- [Running the App](#running-the-app)
- [Web Service API](#web-service-api)
- [OOP Design Principles](#oop-design-principles)
- [Data Storage](#data-storage)

---

## ✨ Features

### Customer Side
- 🔐 Register and log in as a customer
- 🏪 Browse and search restaurants by name, cuisine, or area
- 🔃 Sort restaurants by name, delivery fee, or estimated delivery time
- 🍽️ View restaurant menus with categories and availability
- 🛒 Add items to cart with quantity selection and add-on customization
- 🏷️ Apply discount coupons (flat amount or percentage)
- 📦 Place orders and track their status in real time
- 📜 View full order history

### Restaurant Owner Side
- 🏬 Register and manage multiple restaurants
- 🕐 Toggle restaurant open/closed status
- ➕ Add, edit, and delete menu items
- ✅ Toggle individual item availability
- 📊 View and manage incoming orders
- ▶️ Advance orders through the delivery lifecycle (Pending → Confirmed → Preparing → Out for Delivery → Delivered)

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| UI Framework | JavaFX 21 with FXML |
| Data Storage | JSON files via Gson |
| Web Service | JAX-WS (SOAP/WSDL) |
| Build Tool | Maven |

---

## 📁 Project Structure

```
FoodDeliveryApp/
├── pom.xml
├── data/                          # JSON data files (auto-created)
│   ├── users.json
│   ├── restaurants.json
│   ├── menus.json
│   ├── orders.json
│   └── coupons.json
└── src/main/
    ├── java/com/fooddelivery/
    │   ├── model/                 # Data classes (User, Order, etc.)
    │   ├── repository/            # JSON read/write layer
    │   ├── service/               # Business logic layer
    │   ├── ui/                    # JavaFX controllers
    │   ├── api/                   # JAX-WS web service
    │   └── util/                  # Helper utilities
    └── resources/fxml/            # JavaFX layout files
```

---

## 🏗️ Architecture

This project follows a **4-layer architecture**:

```
UI Layer  →  Service Layer  →  Repository Layer  →  JSON Files
(JavaFX)     (Business Logic)   (Data Access)        (data/)
```

| Layer | Package | Responsibility |
|---|---|---|
| Model | `com.fooddelivery.model` | Plain data classes — no business logic |
| Repository | `com.fooddelivery.repository` | All file I/O via Gson — nothing else touches files |
| Service | `com.fooddelivery.service` | All business rules, validation, calculations |
| UI | `com.fooddelivery.ui` | JavaFX controllers — calls services only |
| API | `com.fooddelivery.api` | JAX-WS SOAP web service endpoints |

---

## 🚀 Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.8+
- IntelliJ IDEA (recommended) or any Maven-compatible IDE

### Clone the repository

```bash
git clone https://github.com/your-username/food-delivery-app.git
cd food-delivery-app
```

### Install dependencies

```bash
mvn dependency:resolve
```

### Initialize data files

Create a `data/` folder in the project root and add these empty JSON files:

```bash
mkdir data
echo "[]" > data/users.json
echo "[]" > data/restaurants.json
echo "[]" > data/menus.json
echo "[]" > data/orders.json
echo "[]" > data/coupons.json
```

---

## ▶️ Running the App

### Using Maven (recommended)

```bash
mvn javafx:run
```

### Using IntelliJ IDEA

1. Open the project in IntelliJ
2. Right-click `pom.xml` → **Maven → Reload Project**
3. Go to **Run → Edit Configurations → + → Maven**
4. Set command line to `javafx:run`
5. Click the green **▶ Run** button

### On successful launch you will see

```
==============================================
 Web Service running at: http://localhost:8888/restaurant
 WSDL available at:      http://localhost:8888/restaurant?wsdl
==============================================
```

The JavaFX login window will open alongside the running web service.

---

## 🌐 Web Service API

The app exposes a **JAX-WS SOAP web service** that runs automatically when the application starts.

### WSDL endpoint

```
http://localhost:8888/restaurant?wsdl
```

Open this URL in any browser while the app is running to view the full WSDL contract.

### Exposed operations

| Operation | Parameter | Description |
|---|---|---|
| `getRestaurantsByArea` | `area: String` | Returns all restaurants in a delivery area |
| `getAllOpenRestaurants` | — | Returns all currently open restaurants |
| `searchRestaurants` | `keyword: String` | Search by name, cuisine, or area |
| `getRestaurantByName` | `name: String` | Returns details of one restaurant |
| `getMenuByRestaurantName` | `restaurantName: String` | Returns available menu items |
| `getDeliveryInfoByArea` | `area: String` | Returns delivery fee and time estimates |

### Testing with SoapUI

1. Download [SoapUI](https://www.soapui.org) (free)
2. New SOAP Project → paste `http://localhost:8888/restaurant?wsdl`
3. SoapUI auto-generates test requests for each operation
4. Fill in the parameter value and click **Send**

---

## 🧠 OOP Design Principles

| Principle | Where it's applied |
|---|---|
| **Encapsulation** | All model fields are `private` with public getters/setters |
| **Single Responsibility** | Each class has exactly one job — `JsonFileUtil` only does file I/O, `UserService` only handles user logic |
| **Open-Closed** | `OrderStatus` and `SearchService.SortOption` enums are extendable without modifying existing code |
| **Repository Pattern** | Data storage is abstracted — swapping JSON for a database only requires changing repository classes |
| **MVC Pattern** | JavaFX FXML (View) is fully separated from Controller logic |
| **DTO Pattern** | `RestaurantInfo` is a Data Transfer Object used only for API responses, decoupled from the internal model |

---

## 💾 Data Storage

All data is persisted as JSON files in the `data/` folder using **Google Gson**.

| File | Contents |
|---|---|
| `users.json` | Registered users (passwords stored as SHA-256 hashes) |
| `restaurants.json` | Restaurant profiles and schedules |
| `menus.json` | All menu items across all restaurants |
| `orders.json` | Placed orders with full cart snapshots |
| `coupons.json` | Discount coupon codes |

The `JsonFileUtil` class handles all read/write operations using Java Generics — one method works for every model type via Gson's `TypeToken`.

---

## 📦 Key Dependencies

```xml
<!-- JavaFX UI -->
<dependency>
    <groupId>org.openjfx</groupId>
    <artifactId>javafx-controls</artifactId>
    <version>21.0.2</version>
</dependency>

<!-- JSON serialization -->
<dependency>
    <groupId>com.google.code.gson</groupId>
    <artifactId>gson</artifactId>
    <version>2.10.1</version>
</dependency>

<!-- JAX-WS SOAP web service -->
<dependency>
    <groupId>com.sun.xml.ws</groupId>
    <artifactId>jaxws-rt</artifactId>
    <version>4.0.2</version>
</dependency>
```

---

## 👤 Author

**MD. Zahin Uddin Nirob**
