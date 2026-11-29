# Smart Clinic Management System – Architecture Design

## Section 1: Architecture Summary

This Spring Boot application follows a clean three-tier architecture that combines both Spring MVC and RESTful web services. Server-rendered Thymeleaf templates are used to deliver interactive web views for the Admin and Doctor dashboards, while JSON-based REST APIs power client-side modules such as Appointments, Patient Dashboard, and Patient Records. 

All incoming requests from both MVC and REST controllers are routed through a centralized Service Layer, which enforces business logic and validation rules. Depending on the data type, the Service Layer delegates persistence operations to two separate database technologies: MySQL (via Spring Data JPA entities) for structured relational data like patients, doctors, appointments, and admins, and MongoDB (via Spring Data MongoDB documents) for flexible, unstructured prescription records.

## Section 2: Numbered Flow of Data and Control

1. **User Interface Layer:** Users interact with the system either through server-rendered Thymeleaf web dashboards (`AdminDashboard`, `DoctorDashboard`) in the browser or through client modules and external consumers (`Appointments`, `PatientDashboard`, `PatientRecord`) that communicate via HTTP and JSON.
2. **Controller Layer:** Incoming requests are routed based on URL paths and HTTP methods to either Thymeleaf Controllers (for HTML views) or REST Controllers (for JSON payloads), which validate inputs and coordinate the request flow.
3. **Service Layer:** Both controller types delegate processing to the centralized Service Layer, where core business rules, availability checks, and cross-entity workflows are executed.
4. **Repository Layer:** The Service Layer communicates with the data access layer, choosing between Spring Data JPA Repositories for relational operations and Spring Data MongoDB Repositories for document-based operations.
5. **Database Access:** The repositories interact directly with their respective database engines—MySQL for normalized relational tables (`Patient`, `Doctor`, `Appointment`, `Admin`) and MongoDB for flexible collections (`Prescription`).
6. **Model Binding:** Retrieved database records are mapped back into object-oriented Java models—converting relational rows into `@Entity`-annotated JPA classes and BSON/JSON documents into `@Document`-annotated MongoDB classes.
7. **Application Models in Use:** Finally, the populated models are returned to the controllers, which either pass them into Thymeleaf templates to render dynamic HTML pages or serialize them (or DTOs) into JSON responses for REST API clients.
