# Bakery REST API – Full Project Documentation

## 1) Project Overview
This project is a RESTful backend for a bakery e-commerce system built with:
- **Java 21**
- **Spring Boot 4.0.2**
- **Maven**
- **Spring Security + JWT**
- **Spring Data JPA (Hibernate)**
- **SQL Server**
- **Swagger/OpenAPI**

It implements complete separation between **User** and **Admin** capabilities and follows a layered architecture:
- Controller
- Service Interface + Implementation
- Repository
- Entity
- DTO
- Config/Security/Exception

---

## 2) Implemented Core Modules

### 2.1 Authentication & Authorization
- Register (`/api/auth/register`)
- Login (`/api/auth/login`)
- Logout endpoint (`/api/auth/logout`, stateless token discard instruction)
- JWT token generation and validation
- Role-based access:
    - Public: Auth + product listing + Swagger
    - Admin only: `/api/admin/**`
    - User/Admin authenticated: `/api/user/**`

### 2.2 User Module
- View profile
- Update profile
- View available products
- Cart operations (add/remove/list/clear)
- Checkout from cart
- View order history
- Track order status by order ID

### 2.3 Admin Module
- View all products
- Create product with JPG upload
- Update product (optional new JPG)
- Delete product
- View all users
- Delete user
- View all orders
- Update order delivery status

### 2.4 Product Image Upload Module
- Accepts `multipart/form-data`
- Accepts only `.jpg` / `.jpeg` and JPEG MIME types
- Auto-creates folder (`media/products`)
- Saves image with UUID filename
- Stores generated image URL in DB (`/media/products/<uuid>.jpg`)
- Serves uploaded files with static resource handler (`/media/**`)

---

## 3) Layered Architecture and How It Works

### 3.1 Controller Layer
Controllers expose REST endpoints and delegate business logic to services.

Controller groups:
- `AuthController`
- `controller/user/*`
- `controller/admin/*`

### 3.2 Service Layer
- `service/interfaces/*`: contracts (clean abstraction)
- `service/impl/*`: business logic implementation

Key responsibilities:
- validation rules
- user ownership checks
- cart-to-order conversion
- payment record creation
- image storage integration

### 3.3 Repository Layer
Spring Data JPA repositories handle persistence.

Repositories:
- `UserRepository`
- `ProductRepository`
- `CartItemRepository`
- `OrderRepository`
- `PaymentRepository`

### 3.4 Entity Layer
Domain entities model system state:
- `User`
- `Product`
- `CartItem`
- `Order`
- `OrderItem`
- `Payment`

### 3.5 DTO Layer
DTOs define API request/response contracts, e.g.
- Auth: `RegisterRequest`, `AuthRequest`, `AuthResponse`
- Product: `ProductResponse`
- Cart: `CartItemRequest`, `CartResponse`
- Order: `CheckoutRequest`, `OrderResponse`, `OrderStatusUpdateRequest`
- User: `UserResponse`, `UpdateProfileRequest`

### 3.6 Security Layer
- `JwtService`: token creation, subject extraction, validation
- `JwtAuthenticationFilter`: parses `Authorization: Bearer <token>` and authenticates request
- `CustomUserDetailsService`: loads user from DB for authentication
- `SecurityConfig`: central route authorization + stateless session setup

### 3.7 Exception Handling
`GlobalExceptionHandler` maps application exceptions to HTTP response payloads:
- `ResourceNotFoundException` -> `404`
- `BadRequestException` -> `400`
- Validation errors -> `400`
- Unhandled exception -> `500`

---

## 4) Security & Access Matrix

| Route Prefix | Access |
|---|---|
| `/api/auth/**` | Public |
| `/api/products/**` | Public |
| `/swagger-ui/**`, `/swagger-ui.html`, `/api-docs/**` | Public |
| `/api/user/**` | Authenticated USER or ADMIN |
| `/api/admin/**` | ADMIN only |

- Passwords are hashed using BCrypt.
- Auth is stateless (JWT), no HTTP session state.

---

## 5) Database Model (High-level)

### 5.1 User
Contains account and profile fields:
- id, fullName, email, password, phone, address, role, active, timestamps

### 5.2 Product
Catalog item:
- id, name, description, price, category, imageUrl, available

### 5.3 CartItem
Many cart rows per user, each linked to product:
- unique `(user_id, product_id)` constraint to avoid duplicates

### 5.4 Order & OrderItem
Order header + item lines:
- `Order` stores status, total, address
- `OrderItem` stores product snapshot values (quantity, unitPrice)

### 5.5 Payment
One payment row per order:
- payment method
- payment status
- amount

---

## 6) Detailed Workflow

### 6.1 Registration & Login Workflow
1. User registers via `/api/auth/register`.
2. Password is hashed.
3. Role defaults to `ROLE_USER`.
4. JWT token is generated and returned.
5. User logs in via `/api/auth/login` and receives JWT.
6. Client sends JWT in `Authorization` header for protected APIs.

### 6.2 Product Browsing Workflow
1. Public endpoint `/api/products` returns only available products.
2. Response includes metadata + `imageUrl`.

### 6.3 Cart Workflow
1. Authenticated user adds product to cart.
2. Existing cart item quantity is incremented, otherwise new row is created.
3. Cart retrieval calculates line totals and cart grand total.
4. User can remove individual item or clear all.

### 6.4 Checkout Workflow
1. User calls `/api/user/orders/checkout` with delivery address + payment method.
2. System verifies cart is non-empty.
3. Total amount is computed from cart rows.
4. New `Order` and corresponding `OrderItem` rows are created.
5. New `Payment` row is created with `PENDING` status.
6. Cart is cleared.
7. Order response includes order, payment, and line details.

### 6.5 Delivery Tracking Workflow
1. User fetches `/api/user/orders/{orderId}/status`.
2. System verifies order belongs to requesting user.
3. Current order + payment status is returned.

### 6.6 Admin Order Management Workflow
1. Admin lists all orders.
2. Admin updates order status via `/api/admin/orders/{orderId}/status`.
3. If updated to `DELIVERED`, payment status auto-updates to `SUCCESS`.

### 6.7 Product Image Upload Workflow
1. Admin submits multipart form with product fields + `image` file.
2. Server validates file extension and MIME (`jpg/jpeg`).
3. Server creates target directory automatically if absent.
4. Image saved with generated UUID filename.
5. URL path is generated and stored in `Product.imageUrl`.
6. Image becomes accessible under `/media/products/<file>.jpg`.

---

## 7) Complete API Inventory (21 APIs)

## 7.1 Auth APIs (3)
1. `POST /api/auth/register` – register new user and return token
2. `POST /api/auth/login` – authenticate and return token
3. `POST /api/auth/logout` – client-side token discard message

## 7.2 Public Product APIs (1)
4. `GET /api/products` – list available products

## 7.3 User Profile APIs (2)
5. `GET /api/user/profile` – fetch logged-in profile
6. `PUT /api/user/profile` – update logged-in profile

## 7.4 User Cart APIs (4)
7. `GET /api/user/cart` – get full cart with totals
8. `POST /api/user/cart` – add product to cart
9. `DELETE /api/user/cart/{cartItemId}` – remove one cart row
10. `DELETE /api/user/cart` – clear entire cart

## 7.5 User Order APIs (3)
11. `POST /api/user/orders/checkout` – create order from cart
12. `GET /api/user/orders` – list user’s orders
13. `GET /api/user/orders/{orderId}/status` – track specific order status

## 7.6 Admin Product APIs (4)
14. `GET /api/admin/products` – list all products
15. `POST /api/admin/products` – create product with JPG upload
16. `PUT /api/admin/products/{id}` – update product (+ optional JPG)
17. `DELETE /api/admin/products/{id}` – delete product

## 7.7 Admin Order APIs (2)
18. `GET /api/admin/orders` – list all orders
19. `PATCH /api/admin/orders/{orderId}/status` – update order status

## 7.8 Admin User APIs (2)
20. `GET /api/admin/users` – list all users
21. `DELETE /api/admin/users/{userId}` – delete user

---

## 8) Request/Response Notes

### 8.1 Authentication Header
Use for protected endpoints:
```http
Authorization: Bearer <JWT_TOKEN>
```

### 8.2 Multipart Product Create Example
```bash
curl -X POST http://localhost:8080/api/admin/products \
  -H "Authorization: Bearer <ADMIN_TOKEN>" \
  -F "name=Chocolate Cake" \
  -F "description=Rich dark chocolate" \
  -F "price=799" \
  -F "category=Cake" \
  -F "available=true" \
  -F "image=@/path/to/cake.jpg;type=image/jpeg"
```

### 8.3 Checkout Body Example
```json
{
  "deliveryAddress": "123 Bakery Street",
  "paymentMethod": "UPI"
}
```

---

## 9) Configuration and Environment

### 9.1 Important Properties
- SQL Server datasource (`spring.datasource.*`)
- Hibernate auto schema update (`spring.jpa.hibernate.ddl-auto=update`)
- Swagger paths
- JWT secret and expiration
- Upload storage path and URL prefix

### 9.2 Default Admin Bootstrap
At startup, if not existing:
- Email: `admin@bakery.com`
- Password: `Admin@123`

---

## 10) Swagger / API Testing
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI docs: `http://localhost:8080/api-docs`

Use Swagger Authorize button with `Bearer <token>` for secured endpoints.

---

## 11) Error Handling Strategy

Standard error response shape:
```json
{
  "error": "error message"
}
```

Common statuses:
- `400` bad request/validation
- `401/403` auth and role failures (Spring Security)
- `404` missing resources
- `500` unexpected server exceptions

---

## 12) What Makes This Project Scalable/Clean
- Layered separation (controller/service/repository)
- Interface-driven services for extensibility
- Stateless authentication (JWT)
- Clear DTO boundaries (no entity leakage to API)
- Centralized exception handling
- Resource ownership checks for user operations
- Dedicated image storage service with configuration-driven paths

---

## 13) Current Known Limitation in This Environment
Build/test commands are blocked here due external dependency download issue for Spring Boot parent `4.0.2` (HTTP 403 from Maven Central in this runtime). Source code structure and feature wiring are documented and implemented.
