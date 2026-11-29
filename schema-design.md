# Smart Clinic Management System – Database Schema Design

## MySQL Database Design

Relational data with strict schemas, referential integrity, and transactional consistency is stored in MySQL.

### Table: patients
- `id`: INT, Primary Key, Auto Increment
- `name`: VARCHAR(100), Not Null
- `email`: VARCHAR(100), Not Null, Unique
- `password`: VARCHAR(255), Not Null
- `phone`: VARCHAR(20), Not Null
- `address`: VARCHAR(255)
- `created_at`: TIMESTAMP, Default CURRENT_TIMESTAMP

### Table: doctors
- `id`: INT, Primary Key, Auto Increment
- `name`: VARCHAR(100), Not Null
- `specialty`: VARCHAR(100), Not Null
- `email`: VARCHAR(100), Not Null, Unique
- `password`: VARCHAR(255), Not Null
- `phone`: VARCHAR(20), Not Null
- `created_at`: TIMESTAMP, Default CURRENT_TIMESTAMP

### Table: doctor_available_times
- `id`: INT, Primary Key, Auto Increment
- `doctor_id`: INT, Foreign Key → `doctors(id)` ON DELETE CASCADE
- `available_time`: VARCHAR(50), Not Null (e.g., `"09:00-10:00"`, `"10:00-11:00"`)

### Table: appointments
- `id`: INT, Primary Key, Auto Increment
- `doctor_id`: INT, Foreign Key → `doctors(id)` ON DELETE RESTRICT
- `patient_id`: INT, Foreign Key → `patients(id)` ON DELETE CASCADE
- `appointment_time`: DATETIME, Not Null
- `status`: INT, Not Null, Default 0 (`0 = Scheduled`, `1 = Completed`, `2 = Cancelled`)

### Table: admin
- `id`: INT, Primary Key, Auto Increment
- `username`: VARCHAR(50), Not Null, Unique
- `password`: VARCHAR(255), Not Null

### Design Decisions & Constraints (MySQL)
- **Unique Constraints:** `email` in `patients` and `doctors`, as well as `username` in `admin`, are marked `UNIQUE` to prevent duplicate user accounts.
- **Deletion Behavior:** If a patient account is deleted (`ON DELETE CASCADE`), their appointments are removed accordingly. For doctors (`ON DELETE RESTRICT` or soft-deactivation), historical appointment records are preserved unless explicitly reassigned or cleared.
- **Overlapping Appointments:** A composite unique constraint on `(doctor_id, appointment_time)` (for active appointments) prevents a doctor from being double-booked at the exact same time slot.
- **Validation:** Email and phone formats are validated at the application layer using Spring Boot Bean Validation (`@Email`, `@Pattern`) before persistence.

---

## MongoDB Collection Design

Flexible, semi-structured, and evolving clinical records—such as prescriptions with variable medication lists, dosages, and pharmacy metadata—are stored in MongoDB.

### Collection: prescriptions

```json
{
  "_id": "ObjectId('64abc1234567890abcdef123')",
  "patientId": 12,
  "patientName": "John Smith",
  "doctorId": 4,
  "appointmentId": 51,
  "medications": [
    {
      "name": "Paracetamol",
      "dosage": "500mg",
      "frequency": "Take 1 tablet every 6 hours",
      "durationDays": 5
    },
    {
      "name": "Ibuprofen",
      "dosage": "400mg",
      "frequency": "Take 1 tablet after meals as needed",
      "durationDays": 3
    }
  ],
  "doctorNotes": "Stay hydrated and rest. Schedule a follow-up if fever persists after 3 days.",
  "refillCount": 2,
  "tags": ["fever", "pain-relief", "outpatient"],
  "pharmacy": {
    "name": "Walgreens SF",
    "location": "Market Street",
    "phone": "+1-415-555-0199"
  },
  "issuedAt": "2026-11-29T10:30:00Z",
  "metadata": {
    "digitalSignatureVerified": true,
    "schemaVersion": "1.0"
  }
}
```

### Design Decisions (MongoDB)
- **Referencing vs. Embedding:** Core relational IDs (`appointmentId`, `patientId`, `doctorId`) link the prescription back to MySQL, while `patientName` is denormalized for fast read performance on dashboards without extra SQL joins.
- **Arrays & Nested Documents:** Using a `medications` array allows a single prescription to contain one or multiple drugs with distinct dosages, while nested objects (`pharmacy`, `metadata`) and `tags` enable schema evolution without rigid table migrations.
