# Bank Account Service

This is a Spring Boot application scaffold for the Bank Account Service.

Project coordinates:
- Group: `com.bank`
- Artifact: `accountservice`
- Name: `bank-account-service`
- Java: 17

Included dependencies:
- Spring Web
- Spring Data JPA
- Spring Security
- Spring Validation
- MySQL Driver
- Lombok

Quick start

1. Configure MySQL and update `src/main/resources/application.properties` with your DB credentials.
2. Build:

   mvn clean package

3. Run:

   mvn spring-boot:run

Notes
- Lombok is added; enable annotation processing in your IDE.
- This scaffold contains the main application class and basic configuration. Add entities, repositories, controllers, and security configuration as needed.
