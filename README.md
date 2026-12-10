# StaySwift Backend

![Backend CI](https://github.com/pobbathi-vivek/stayswift-backend/actions/workflows/ci.yml/badge.svg)

REST API for a multi-hotel booking system. Customers search hotels and book rooms, hotel owners manage their own hotels and bookings, and admins create staff accounts. The frontend is in [stayswift-frontend](https://github.com/pobbathi-vivek/stayswift-frontend).

## Features

- JWT login with BCrypt passwords and three roles: CUSTOMER, HOTEL_OWNER, ADMIN
- Ownership checks: owners manage only their own hotels, rooms and bookings; customers see only their own bookings
- Hotel and room management, with soft delete for hotels
- Room search by dates and guests, and nearby-hotel search by location
- Double-booking protection using a pessimistic row lock and an overlap check in one transaction
- Booking lifecycle: book, cancel, check-in, check-out
- Invoice created at check-out with configurable tax (12% by default)
- Consistent JSON errors with correct 400, 401, 403, 404 and 409 codes
- Automated tests and a GitHub Actions pipeline

## Tech stack

Java 21, Spring Boot 4, Spring Security (JWT), Spring Data JPA / Hibernate, PostgreSQL, Maven, JUnit

## Run locally

**Prerequisites:** Java 21, Maven, PostgreSQL

1. Create the database and user in PostgreSQL:
   - database: `stayswift_db`
   - user: `stayswift_user`
2. Create `src/main/resources/application-dev.properties` (it is git-ignored) with your own values:

   ```properties
   spring.datasource.password=YOUR_DB_PASSWORD
   stayswift.jwt.secret=A_RANDOM_SECRET_AT_LEAST_32_CHARACTERS_LONG
   stayswift.admin.password=YOUR_ADMIN_PASSWORD
   ```

   Alternatively, set the environment variables `DB_PASSWORD`, `JWT_SECRET` and `ADMIN_PASSWORD`. `GOOGLE_MAPS_API_KEY` is optional and is used for geocoding hotel addresses.
3. Start the app:

   ```
   mvn spring-boot:run
   ```

The API runs on `http://localhost:8084`. On first start, an admin account is created with email `admin@stayswift.com` and the password you set.

## Run the tests

```
mvn test
```

## Main endpoints

| Method | Path | Who |
|---|---|---|
| POST | `/api/auth/login` | Public |
| GET | `/api/hotels` | Public |
| POST | `/api/bookings` | Customer |
| POST | `/api/bookings/{id}/check-in` | Owner / Admin |
| POST | `/api/bookings/{id}/check-out` | Owner / Admin |
| GET / POST | `/api/customers/me` | Customer |

## Design notes

- **Layered architecture:** controller, service, repository, with DTO records between the API and the entities.
- **Double booking:** the room row is locked with `SELECT ... FOR UPDATE`, then the overlap rule `existing.checkIn < new.checkOut AND existing.checkOut > new.checkIn` is checked before saving.
- **Transactions:** check-out and invoice creation succeed or fail together.
- **Security:** stateless JWT (HS256, 60 minutes), role rules in the security chain plus object-level checks in `AccessService`.

## Known limitations

No refresh tokens, schema managed by Hibernate `ddl-auto=update` instead of migrations, no pagination yet.
