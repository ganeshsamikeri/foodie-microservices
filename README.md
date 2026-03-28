# 🍔 Foodie — Microservices Backend (Swiggy-like)

Upgraded from your monolith → **7 Spring Boot microservices** with Spring Cloud.

---

## 🏗️ Architecture

```
React Frontend (Vercel)
        │
        ▼
┌──────────────────┐
│   API Gateway    │  :8080  ← JWT filter, routing, CORS
└────────┬─────────┘
         │  lb://
  ┌──────┼─────────────────────┐
  ▼      ▼         ▼           ▼
User  Restaurant  Order     Payment
:8081   :8082     :8083      :8084
                    │
                    └──► Notification :8085

Eureka Server :8761   ← Service Registry
MySQL :3306           ← 4 separate databases
```

---

## 🧩 Services

| Service              | Port | Description                                          |
|----------------------|------|------------------------------------------------------|
| eureka-server        | 8761 | Service discovery & registry                         |
| api-gateway          | 8080 | JWT auth filter, routing, CORS                       |
| user-service         | 8081 | Register, login, JWT issuance (your exact code)      |
| restaurant-service   | 8082 | Restaurants, food menu (your Food model expanded)    |
| order-service        | 8083 | Place/track/cancel orders + admin (your exact code)  |
| payment-service      | 8084 | Mock payment processing & status                     |
| notification-service | 8085 | Order event notifications (in-memory, plug in email) |

---

## 🚀 Quick Start (Docker)

```bash
# Requires: Docker + Docker Compose installed
git clone <your-repo>
cd foodie-microservices

docker-compose up --build

# Eureka Dashboard → http://localhost:8761
# All APIs via Gateway → http://localhost:8080
```

---

## 🚀 Run Locally (without Docker)

```bash
# Start MySQL locally on port 3306 then run each service:
cd eureka-server  && mvn spring-boot:run &
cd api-gateway    && mvn spring-boot:run &
cd user-service   && mvn spring-boot:run &
cd restaurant-service && mvn spring-boot:run &
cd order-service  && mvn spring-boot:run &
cd payment-service    && mvn spring-boot:run &
cd notification-service && mvn spring-boot:run &
```

---

## 🔑 Auth Flow (identical to your monolith)

```
POST /api/auth/register   →  { name, email, password }
POST /api/auth/login      →  { email, password }  →  returns JWT

All protected routes require:
Authorization: Bearer <JWT_TOKEN>
```

---

## 📡 API Endpoints (all via Gateway :8080)

### Auth & Users
```
POST   /api/auth/register
POST   /api/auth/login
GET    /api/users               [ADMIN]
GET    /api/health
```

### Restaurants & Menu
```
GET    /api/restaurants                          [PUBLIC]
GET    /api/restaurants/{id}                     [PUBLIC]
POST   /api/restaurants                          [ADMIN]
PUT    /api/restaurants/{id}                     [ADMIN]
DELETE /api/restaurants/{id}                     [ADMIN]
GET    /api/restaurants/{id}/menu                [PUBLIC]
POST   /api/restaurants/{id}/menu/items          [ADMIN]
PUT    /api/restaurants/{id}/menu/items/{itemId} [ADMIN]
DELETE /api/restaurants/{id}/menu/items/{itemId} [ADMIN]
```

### Orders (your exact endpoints)
```
POST   /api/orders/place                  [USER/ADMIN]
GET    /api/orders/my-orders              [USER/ADMIN]
GET    /api/orders/{id}                   [USER/ADMIN]
PUT    /api/orders/cancel/{orderId}       [USER/ADMIN]
GET    /api/admin/orders/all              [ADMIN]
PUT    /api/admin/orders/{id}/status      [ADMIN]
PUT    /api/admin/orders/{id}/cancel      [ADMIN]
GET    /api/admin/dashboard               [ADMIN]
```

### Payments
```
POST   /api/payments/process/{orderId}    [USER/ADMIN]
GET    /api/payments/order/{orderId}      [USER/ADMIN]
GET    /api/payments/{id}                 [USER/ADMIN]
```

### Notifications
```
GET    /api/notifications/my              [USER/ADMIN]
POST   /api/notifications/send            [internal]
```

---

## ⚙️ Environment Variables

Set these in `docker-compose.yml` or your deploy platform:

```env
SPRING_DATASOURCE_URL=jdbc:mysql://...
SPRING_DATASOURCE_USERNAME=root
SPRING_DATASOURCE_PASSWORD=root1234
JWT_SECRET=foodie-secret-key-foodie-secret-key-123456
EUREKA_URI=http://eureka-server:8761/eureka
```

---

## 🔑 Key Design Decisions

| Decision | Reason |
|---|---|
| JWT validated at Gateway | Single auth point — downstream services trust `X-Auth-User` / `X-Auth-Role` headers |
| Separate DB per service | True microservice isolation — no shared tables |
| OrderItem stores foodName/price | Order-service doesn't need to call restaurant-service at read time |
| Feign clients with fallback | Payment/notification failures don't break order placement |
| Soft deletes | Restaurants and food items are deactivated, not deleted |

---

## 🛠 Tech Stack

- Java 17 + Spring Boot 3.2
- Spring Cloud 2023 (Gateway, Eureka, OpenFeign)
- Spring Security + JWT (jjwt 0.11.5) — same version as your monolith
- Spring Data JPA + Hibernate + MySQL 8
- Docker + Docker Compose
- Lombok

---

## 📁 Project Structure

```
foodie-microservices/
├── docker-compose.yml
├── init.sql
├── eureka-server/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/.../EurekaServerApplication.java
├── api-gateway/
│   ├── Dockerfile, pom.xml
│   └── src/.../filter/JwtAuthFilter.java   ← reactive JWT filter
├── user-service/                            ← YOUR EXACT CODE
│   ├── config/{SecurityConfig, PasswordConfig}
│   ├── security/{JwtFilter, JwtUtil}
│   ├── controller/{AuthController, UserController, HealthController}
│   ├── service/UserService
│   └── model/User
├── restaurant-service/
│   ├── model/{Restaurant, Food}
│   ├── controller/RestaurantController
│   └── service/RestaurantService
├── order-service/                           ← YOUR EXACT CODE
│   ├── model/{Order, OrderItem}
│   ├── controller/{OrderController, AdminOrderController}
│   ├── service/OrderService
│   ├── client/{PaymentClient, NotificationClient}  ← Feign
│   └── config/{SecurityConfig, JwtFilter}
├── payment-service/
│   ├── model/Payment
│   ├── controller/PaymentController
│   └── service/PaymentService
└── notification-service/
    ├── controller/NotificationController
    └── service/NotificationService         ← plug in email here
```

---

## 👨‍💻 Author

Ganesh Samikeri | [GitHub](https://github.com/ganeshasamikeria) | [LinkedIn](https://linkedin.com/in/ganesh-1868642a6)
