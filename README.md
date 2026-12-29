# E-commerce API

The backend of an online shop, built with Spring Boot. It serves two apps: the shop for customers and the back office for the team.

**Live demo**
- Shop: https://shop.207-11-163-143.sslip.io
- Back office: https://admin.207-11-163-143.sslip.io (log in with `demo@demo.com` / `demo1234`, read-only)

![The shop's home page](docs/images/shop.png)

**The front ends:** [shop (Next.js)](https://github.com/bhiri-achraf/ecommerce-storefront) · [back office (Angular)](https://github.com/bhiri-achraf/ecommerce-back-office)

## What it does

- **Catalog:** categories, products, sizes and other variants, images, stock with its history
- **Shopping:** search and filters, cart, coupons, shipping methods, orders, reviews
- **Accounts:** login with JWT and refresh tokens, a list of open sessions, addresses
- **Back office:** products, stock, orders, refunds, coupons, reviews and users, with different rights for each role

There is no real online payment: an admin marks an order as paid.

## Built with

Java 21, Spring Boot 4.2, Spring Security, Spring Data JPA, PostgreSQL 17, Flyway, Lombok, Docker

## Why I built this

This is my first Spring Boot project, after some Java OOP exercises. I took an existing NestJS e-commerce project and rebuilt it in Spring Boot to learn the framework.

## What I learned

- **Entities:** I first wrote them by hand, with getters and setters, then switched to Lombok once I understood what it generates.
- **DTOs:** I use Java records, with validation annotations on the requests.
- **Services and controllers:** `@Service` for the logic, `@RestController` for the routes, and query parameters for search and pages.
- **Repositories:** I extend `JpaRepository`, create queries from method names, and write my own with `@Query`.
- **Locking a row:** two requests can't change the same cart, order or coupon at the same time.
- **Transactions:** with `@Transactional`, if one step fails, everything is rolled back. By default this works for a `RuntimeException`, not for a checked exception.

## Coming from NestJS

Both use dependency injection, but Spring finds my classes by itself: there are no modules with `providers` and `exports` to write.

## Run it on your computer

You need Java 21 and Docker.

1. Start the database:

   ```bash
   docker compose up -d
   ```

2. Create a secret key for the login tokens:

   ```bash
   openssl rand -base64 32
   ```

3. Create a file named `.env` in the project folder, with your key in the first line:

   ```properties
   JWT_SECRET=paste-your-key-here
   # demo products, and the read-only demo account
   app.dev-catalog=true
   app.demo-viewer=true
   ```

4. Start the app (on Windows, use `mvnw.cmd`):

   ```bash
   ./mvnw spring-boot:run
   ```

Flyway creates the tables on the first start. To check that it works, open http://localhost:8080/api/products: you should see the demo products.

## Where things are

| Folder in `src/main/java/com/shop/ecommerce` | What is inside |
|---|---|
| `catalog` | categories, products, variants, stock |
| `sales` | cart, orders, coupons, payments, refunds, shipping |
| `customer` | users, addresses, sessions |
| `content` | images, slider, reviews |
| `auth` | register, login, tokens |
| `config` | security rules and demo data |
| `common` | errors and pages, shared by all the others |

The database changes are in `src/main/resources/db/migration`.
