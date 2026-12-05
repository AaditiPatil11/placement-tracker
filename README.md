# Campus Placement & Job Application Tracker

Java 17 · Spring Boot 3 · Spring Security · Spring Data JPA · Thymeleaf · H2 / MySQL

## Features
- **Authentication**: student registration, login/logout, BCrypt passwords, role-based access (STUDENT / ADMIN), CSRF protection
- **Students**: browse campus drives, one-click apply (CGPA/branch eligibility + deadline checks), track external jobs, edit status & notes, dashboard stats
- **Placement officer (admin)**: post/edit/close drives, view applicants, update each applicant's status, see all students and overall stats

## Run locally
```bash
mvn spring-boot:run
# open http://localhost:8080
```
Seeded admin: `admin@college.edu` / `Admin@123` (override with `ADMIN_EMAIL` / `ADMIN_PASSWORD`).
Students register themselves at `/register`. Default DB is a file-based H2 at `./data/`.

## Build a runnable jar
```bash
mvn clean package
java -jar target/placement-tracker-1.0.0.jar
```

## Publish (production)
1. Create a MySQL database (e.g. on Railway, Aiven, PlanetScale-compatible host, or your own server).
2. Set environment variables on your host:
   - `DB_URL=jdbc:mysql://HOST:3306/placement?useSSL=true&serverTimezone=UTC`
   - `DB_USER`, `DB_PASSWORD`
   - `ADMIN_EMAIL`, `ADMIN_PASSWORD` (use a strong password)
   - `PORT` is read automatically.
3. Deploy with the included `Dockerfile` (Render, Railway, Fly.io, Azure/AWS container services) or run the jar on any VPS.
4. Put it behind HTTPS (most hosts do this for you).

Tables are created automatically on first start (`spring.jpa.hibernate.ddl-auto=update`).

## Structure
```
model/       AppUser, JobDrive, JobApplication, enums
repository/  Spring Data JPA repositories
service/     UserService (UserDetailsService), RegisterForm
config/      SecurityConfig, DataSeeder
controller/  Auth, Dashboard, Student, Admin
resources/templates, static/css   Thymeleaf pages + styles
```
