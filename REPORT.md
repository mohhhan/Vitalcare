# PROJECT REPORT: VITALCARE – SMART HEALTHCARE MANAGEMENT SYSTEM

---

## 1. Title Page
- **Project Title**: VitalCare – Smart Healthcare Management System
- **Course**: Programming Paradigms
- **Student Name**: `[INSERT STUDENT NAME]`
- **USN / Roll Number**: `[INSERT USN / ROLL NUMBER]`
- **Department**: `[INSERT DEPARTMENT NAME]`
- **College / University**: `[INSERT COLLEGE / UNIVERSITY NAME]`
- **Project Guide**: `[INSERT GUIDE NAME]`
- **Academic Year**: `[INSERT ACADEMIC YEAR]`

---

## 2. Declaration
I, `[INSERT STUDENT NAME]` (`[INSERT USN]`), hereby declare that the project work entitled **"VitalCare – Smart Healthcare Management System"** submitted to `[INSERT COLLEGE / UNIVERSITY NAME]` is a bonafide record of original work carried out by me under the guidance of `[INSERT GUIDE NAME]` for the Programming Paradigms course.

**Signature**: ____________________  
**Date**: `[INSERT DATE]`

---

## 3. Acknowledgement
I express my sincere gratitude to `[INSERT GUIDE NAME]`, `[INSERT HOD NAME]`, and the faculty of `[INSERT DEPARTMENT NAME]` at `[INSERT COLLEGE / UNIVERSITY NAME]` for their guidance, encouragement, and support throughout this project.

---

## 4. Abstract
VitalCare is a full-stack, database-connected healthcare management web application built using **Java 17, Spring Boot, Thymeleaf, CSS3, and MySQL 8**. Designed strictly around server-side Java programming paradigms without client-side JavaScript logic, VitalCare enables patients to register securely with BCrypt hashing, book and cancel doctor consultations, generate and verify ZXing QR-encoded digital prescriptions, manage daily medicine reminders, subscribe to chronic care plans, and place demonstration medicine orders.

---

## 5. Introduction
Modern patients juggle appointments, paper prescriptions, daily medication schedules, and recurring refills. VitalCare unifies these workflows into a single responsive web portal backed by a normalized relational MySQL database, demonstrating clean Object-Oriented and Modular Programming principles in Java.

---

## 6. Problem Statement
Traditional patient record management relies on fragmented paper prescriptions, manual appointment tracking, and error-prone medication schedules. Patients lack a centralized, secure, database-backed system to store prescriptions, verify them via QR codes, and track daily doses.

---

## 7. Objectives
1. Build a complete Java Spring Boot + MySQL 8 healthcare portal with zero JavaScript business logic.
2. Implement secure patient authentication using BCrypt and HTTP sessions with strict per-patient data isolation.
3. Provide real QR code generation and image decoding using the Java ZXing library.
4. Demonstrate OOP, Modular Architecture, Exception Handling, Collections/Generics, and Interfaces naturally in Java.

---

## 8. Scope of the Project
The system covers patient registration/login, dashboard overview, doctor directory and appointment booking, QR prescription creation/download/verification, medicine reminder CRUD with filtering, chronic care subscription and demo cart ordering, and profile management. Real-time WebRTC video streaming, live payment gateways, and OS-level push notifications are outside the Java-only academic scope and are clearly marked as demonstrations.

---

## 9. Existing System
Existing small-clinic workflows often rely on physical prescription slips, phone-based appointment scheduling, and unverified static web forms that do not persist patient data securely.

---

## 10. Proposed System
VitalCare replaces fragmented manual tracking with a 3-tier Spring Boot MVC architecture connected to a 9-table MySQL 8 relational database, ensuring ACID-compliant persistence, BCrypt password security, and ZXing QR verification.

---

## 11. Software and Hardware Requirements
- **Software**: JDK 17+, Apache Maven 3.8+, MySQL 8.0+, Visual Studio Code, Modern Web Browser.
- **Hardware**: Dual-core processor or higher, 4 GB RAM minimum (8 GB recommended), 1 GB free disk space.

---

## 12. Technology Stack
| Layer | Technology |
|---|---|
| Language | Java 17 |
| Backend Framework | Spring Boot 3.2.5 (Spring Web MVC, Spring Data JPA, Hibernate) |
| Frontend Templates | Thymeleaf + HTML5 + CSS3 |
| Database | MySQL 8 |
| Security | BCrypt (`spring-security-crypto`) + `HandlerInterceptor` Session Guard |
| QR Engine | Google ZXing (`core` & `javase` 3.5.3) |
| Testing | JUnit 5 + H2 In-Memory Database |

---

## 13. System Architecture
VitalCare follows a layered **Model–View–Controller (MVC)** and **Service–Repository** architecture:
1. **Presentation Layer**: Thymeleaf HTML templates + `style.css`.
2. **Controller Layer**: Spring `@Controller` classes handling HTTP GET/POST requests and `HttpSession`.
3. **Service Layer**: Interfaces and `@Service` implementations containing all business logic and `@Transactional` boundaries.
4. **Repository Layer**: Spring Data `JpaRepository` interfaces executing SQL via Hibernate.
5. **Database Layer**: MySQL 8 `vitalcare` relational database.

---

## 14. Use Case Description
- **Patient**: Register, Login, View Dashboard, Browse Doctors, Book/Cancel Appointments, Create/Download/Scan QR Prescriptions, Add/Edit/Mark/Delete Medicine Reminders, Subscribe to Chronic Care, Add to Cart & Place Demo Orders, Edit Health Profile, Logout.

---

## 15. Data Flow Description
1. Browser submits an HTML form (`POST`) to a Spring Controller.
2. `AuthInterceptor` verifies `LOGGED_IN_PATIENT_ID` in `HttpSession`.
3. Controller delegates to the Service layer.
4. Service validates business rules, executes calculations or ZXing QR encoding, and persists via JPA Repository to MySQL.
5. Controller redirects (`PRG` pattern) with flash messages and renders updated Thymeleaf views.

---

## 16. Database Design
The `vitalcare` database consists of 9 normalized tables: `patients`, `doctors`, `appointments`, `prescriptions`, `medicine_reminders`, `medicines`, `medicine_orders`, `medicine_order_items`, and `subscriptions`. All child tables reference parent primary keys via `FOREIGN KEY` constraints with `ON DELETE CASCADE`.

---

## 17. ER Diagram (Mermaid Syntax)
```mermaid
erDiagram
    PATIENTS ||--o{ APPOINTMENTS : books
    DOCTORS ||--o{ APPOINTMENTS : attends
    PATIENTS ||--o{ PRESCRIPTIONS : owns
    PATIENTS ||--o{ MEDICINE_REMINDERS : schedules
    PATIENTS ||--o{ MEDICINE_ORDERS : places
    PATIENTS ||--o{ SUBSCRIPTIONS : subscribes
    MEDICINE_ORDERS ||--|{ MEDICINE_ORDER_ITEMS : contains
    MEDICINES ||--o{ MEDICINE_ORDER_ITEMS : referenced_in

    PATIENTS {
        bigint id PK
        varchar full_name
        varchar email UK
        varchar password_hash
        int age
        varchar gender
        varchar blood_group
        varchar mobile_number
        varchar medical_conditions
    }
    DOCTORS {
        bigint id PK
        varchar full_name
        varchar email UK
        varchar specialization
        int experience_years
        double rating
        varchar availability_status
    }
    APPOINTMENTS {
        bigint id PK
        bigint patient_id FK
        bigint doctor_id FK
        date appointment_date
        varchar appointment_time
        varchar status
    }
    PRESCRIPTIONS {
        bigint id PK
        bigint patient_id FK
        varchar doctor_name
        varchar diagnosis
        text medicines
        date prescription_date
        varchar qr_code_token UK
        longtext qr_code_base64
    }
    MEDICINE_REMINDERS {
        bigint id PK
        bigint patient_id FK
        varchar medicine_name
        varchar dosage
        varchar frequency
        varchar reminder_times
        varchar meal_instruction
        varchar duration
        varchar status
    }
    MEDICINES {
        bigint id PK
        varchar name UK
        varchar pack_description
        varchar manufacturer
        decimal price
    }
    MEDICINE_ORDERS {
        bigint id PK
        varchar order_code UK
        bigint patient_id FK
        decimal subtotal
        decimal discount
        decimal final_total
        varchar order_status
    }
    MEDICINE_ORDER_ITEMS {
        bigint id PK
        bigint order_id FK
        bigint medicine_id FK
        int quantity
        decimal line_total
    }
    SUBSCRIPTIONS {
        bigint id PK
        bigint patient_id FK
        varchar plan_name
        varchar condition_focus
        int discount_percent
        varchar status
    }
```

---

## 18. Module Description
1. **Authentication Module**: Registration, BCrypt hashing, Login, Session guard, Logout.
2. **Dashboard Module**: Greeting, sample vitals, conditions, upcoming appointments, today's medicines, quick actions.
3. **Doctor Consultation Module**: Specialist directory, appointment booking/cancellation, video consultation demo.
4. **QR Prescription Module**: Digital prescription creation, ZXing QR PNG generation/download, QR image & token verification.
5. **Smart Medicine Reminder Module**: CRUD reminders, Taken/Pending toggle, All/Active/Completed filters.
6. **Auto Medicine Booking Module**: Chronic Care 20% discount subscription, session cart, Java `BigDecimal` totals, MySQL order history.
7. **My Health Profile Module**: Live DB counts + profile update form.

---

## 19. Programming Paradigms Concepts Used
- **Encapsulation**: Private entity fields with getters/setters across `com.vitalcare.model.*` and `com.vitalcare.dto.*`.
- **Abstraction & Inheritance**: `BaseEntity` (`@MappedSuperclass`) -> `Person` (`@MappedSuperclass`) -> `Patient` and `Doctor`; `BaseController` extended by all protected MVC controllers.
- **Polymorphism**: `Person.getDisplayTitle()` overridden in `Patient` and `Doctor`; `QrCodeGenerator` interface implemented by `ZxingQrCodeGenerator`; all 6 Service interfaces implemented by `*ServiceImpl` classes.
- **Modular Programming**: Clean separation into `controller`, `service`, `repository`, `model`, `dto`, `config`, `exception`, and `util` packages.
- **Exception Handling**: Custom runtime exceptions (`DuplicateEmailException`, `InvalidCredentialsException`, `ResourceNotFoundException`, `UnauthorizedAccessException`), `GlobalExceptionHandler` (`@ControllerAdvice`), and `try/catch` in `ZxingQrCodeGenerator` and controllers.
- **Collections & Generics**: `List<T>`, `Map<Long, Integer>` (session cart), `Optional<T>`, and `JpaRepository<T, Long>`.

---

## 20. Explanation of Important Java Classes
- `BaseEntity` & `Person`: Shared entity inheritance hierarchy with audit timestamps and polymorphic display titles.
- `AuthInterceptor`: Intercepts protected routes to enforce session authentication.
- `ZxingQrCodeGenerator`: Encodes prescription payloads to PNG/Base64 and decodes uploaded QR images.
- `MedicineOrderServiceImpl`: Computes exact `BigDecimal` subtotals, 20% subscription discounts, and persists orders with line items.

---

## 21. Testing and Test Cases
Automated JUnit 5 tests in `VitalCareServiceTests.java` verify:
1. Patient registration & BCrypt password hashing.
2. Duplicate email rejection (`DuplicateEmailException`).
3. Valid and invalid password authentication.
4. Appointment creation linked to seeded doctors.
5. Medicine reminder creation with `Pending` default status.
6. Prescription QR code generation (non-empty Base64 & unique token).
7. Cart order total calculation with and without a 20% Chronic Care subscription.

---

## 22. Screenshots Section
- `[INSERT SCREENSHOT 1: Login & Registration Pages]`
- `[INSERT SCREENSHOT 2: Patient Dashboard]`
- `[INSERT SCREENSHOT 3: Doctor Consultation & Appointment Booking]`
- `[INSERT SCREENSHOT 4: QR Prescription Generation & Verification]`
- `[INSERT SCREENSHOT 5: Smart Medicine Reminders]`
- `[INSERT SCREENSHOT 6: Auto Medicine Orders & Cart]`
- `[INSERT SCREENSHOT 7: My Health Profile]`

---

## 23. Advantages
- 100% server-side Java logic with strong type safety and clean OOP structure.
- Real MySQL relational persistence with foreign-key integrity.
- Real ZXing QR code generation and image decoding.
- Strict per-patient ownership checks on all records.

---

## 24. Limitations
- Live WebRTC video calling requires client-side JavaScript and a media server; implemented as an honest UI demonstration.
- Automatic OS/browser push notifications require JavaScript Web Notifications API; reminders are tracked server-side.
- Medicine ordering is an academic simulation with no real payment gateway or pharmacy fulfillment.

---

## 25. Future Enhancements
- Doctor/Admin role dashboards with Spring Security RBAC.
- Email/SMS reminder scheduling via Spring `@Scheduled` and SMTP/Twilio.
- Wearable device API integration for live vitals instead of sample readings.

---

## 26. Conclusion
VitalCare successfully demonstrates how Java 17, Spring Boot, Thymeleaf, ZXing, and MySQL 8 can be combined to build a secure, modular, and practical healthcare management application that satisfies both functional requirements and Programming Paradigms principles.

---

## 27. References
1. Spring Boot Documentation – https://spring.io/projects/spring-boot
2. Thymeleaf Documentation – https://www.thymeleaf.org/documentation.html
3. Google ZXing Library – https://github.com/zxing/zxing
4. MySQL 8.0 Reference Manual – https://dev.mysql.com/doc/refman/8.0/en/
