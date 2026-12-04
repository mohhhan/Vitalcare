# VitalCare – Smart Healthcare Management System

A complete, database-connected **Java 17 + Spring Boot + Thymeleaf + MySQL 8** healthcare management web application built for a Programming Paradigms academic assignment.

## Features
1. **Patient Authentication**: Registration with validation, duplicate email rejection, BCrypt password hashing, session-based login/logout, and strict per-patient data isolation.
2. **Patient Dashboard**: Time-based greeting, sample health vitals, active medical conditions, upcoming appointments, today's medicines, and quick actions.
3. **Doctor Consultation**: Pre-seeded specialist directory, appointment booking/cancellation stored in MySQL, and an honest academic video consultation demonstration interface.
4. **QR Prescription System**: Create digital prescriptions, generate real QR codes using **Google ZXing**, download QR PNG files, and scan/verify QR images or tokens.
5. **Smart Medicine Reminders**: Add, edit, delete, filter (All / Active / Completed), and mark reminders as Taken or Pending.
6. **Auto Medicine Booking**: Chronic Care Monthly Auto-Refill subscription (20% demonstration discount) and Java-calculated medicine cart with order history.
7. **My Health Profile**: Update patient details in MySQL and view live database-driven health summary metrics.

---

## Technology Stack
- **Language**: Java 17+
- **Backend**: Spring Boot 3.2.5 (Spring MVC, Spring Data JPA, Hibernate)
- **Frontend**: Thymeleaf + HTML5 + CSS3 (**No JavaScript** used for application logic)
- **Database**: MySQL 8
- **Build Tool**: Apache Maven
- **Security**: BCrypt (`spring-security-crypto`) + Session `AuthInterceptor`
- **QR Code**: Google ZXing (`core` + `javase`)
- **Testing**: JUnit 5 + H2 In-Memory Test Database

---

## Software Installation Guide

### 1. Install JDK 17+
- Download and install **Eclipse Temurin JDK 17** or **Oracle JDK 17**.
- Verify in terminal: `java -version`

### 2. Install Apache Maven
- Download Maven from https://maven.apache.org/download.cgi and add `bin` to your system `PATH`.
- Verify in terminal: `mvn -version`

### 3. Install MySQL 8
- Install **MySQL Community Server 8** and **MySQL Workbench**.
- Remember the `root` password you set during installation.

### 4. Create the Database
Open MySQL Workbench or MySQL CLI and run the provided `database.sql` file:
```sql
SOURCE /path/to/VitalCare/database.sql;
```
Or simply create the database `CREATE DATABASE vitalcare;` — Spring Boot + `DataSeeder.java` will automatically create all tables and seed the 4 doctors and 3 medicines on startup.

### 5. Configure MySQL Credentials
Open `src/main/resources/application.properties` and update your MySQL username and password:
```properties
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

---

## Running in Visual Studio Code
1. Open **VS Code** and install these extensions:
   - **Extension Pack for Java** (Microsoft)
   - **Spring Boot Extension Pack** (VMware)
2. Go to **File → Open Folder...** and select the `VitalCare` folder.
3. Open the VS Code integrated terminal (`Ctrl + ~`) and run:
```bash
mvn clean test
mvn spring-boot:run
```
4. Open your browser and visit:
   **http://localhost:8080**

---

## Common Errors & Solutions
- **Access denied for user 'root'@'localhost'**: Update `spring.datasource.password` in `src/main/resources/application.properties` to match your MySQL password.
- **Port 8080 already in use**: Change `server.port=8081` in `application.properties`.
- **Maven not recognized**: Ensure Maven's `bin` folder is added to your system `PATH` and restart VS Code.
