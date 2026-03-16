# Ali Bank - Full Stack Banking Web Application

Ali Bank is a Spring Boot + MySQL banking application with role-based authentication for Admin and Customer users.

## Tech Stack
- Java 17, Spring Boot 3
- Spring Security
- Spring Data JPA (Hibernate)
- MySQL
- Thymeleaf, Bootstrap 5, JavaScript (Fetch API)

## Default Login Credentials
- Admin: `admin` / `admin123`
- Customer 1: `customer1` / `pass123`
- Customer 2: `customer2` / `pass123`

## Run Instructions
1. Create/verify MySQL is running.
2. Update credentials in `src/main/resources/application.properties` if needed.
3. Run:
   ```bash
   mvn spring-boot:run
   ```
4. Open `http://localhost:8080`.

## Notes
- Data is seeded on startup if missing.
- Money transfer is transactional and validates account + balance.
- Date format in UI/API: `dd-MM-yyyy HH:mm:ss`.
