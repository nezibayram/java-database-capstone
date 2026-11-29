# User Story Template

**Title:**
_As a [user role], I want [feature/goal], so that [reason]._

**Acceptance Criteria:**
1. [Criteria 1]
2. [Criteria 2]
3. [Criteria 3]

**Priority:** [High/Medium/Low]
**Story Points:** [Estimated Effort in Points]
**Notes:**
- [Additional information or edge cases]

---

# Admin User Stories

### Story 1: Admin Login
**Title:**
_As an admin, I want to log into the portal with my username and password, so that I can manage the platform securely._

**Acceptance Criteria:**
1. The admin can enter a valid username and password on the login page.
2. Upon successful authentication, the admin is redirected to the Admin Dashboard.
3. Invalid credentials display a clear error message without granting access.

**Priority:** High
**Story Points:** 3
**Notes:**
- Passwords must be securely hashed and validated against the Admin table in MySQL.

---

### Story 2: Admin Logout
**Title:**
_As an admin, I want to log out of the portal, so that I can protect system access._

**Acceptance Criteria:**
1. A Logout button is visible on the Admin Dashboard.
2. Clicking Logout invalidates the current session/token and redirects to the login page.
3. Protected admin routes cannot be accessed after logging out without re-authenticating.

**Priority:** High
**Story Points:** 2
**Notes:**
- Ensure session cookies or JWT tokens are cleared on the client side.

---

### Story 3: Add Doctor Profile
**Title:**
_As an admin, I want to add doctors to the portal, so that new medical staff can be onboarded and scheduled._

**Acceptance Criteria:**
1. The admin can open an "Add Doctor" form from the Admin Dashboard.
2. Required fields (name, email, specialty, password, phone) are validated before submission.
3. Submitting valid data saves the new doctor in MySQL and updates the doctor list immediately.

**Priority:** High
**Story Points:** 5
**Notes:**
- Duplicate email addresses should be rejected with an informative validation error.

---

### Story 4: Delete Doctor Profile
**Title:**
_As an admin, I want to delete a doctor's profile from the portal, so that inactive or former doctors are removed from the system._

**Acceptance Criteria:**
1. Each doctor entry on the Admin Dashboard displays a Delete option.
2. A confirmation prompt appears before permanently deleting the record.
3. Confirming deletion removes the doctor from the MySQL database and refreshes the list.

**Priority:** Medium
**Story Points:** 3
**Notes:**
- Handle foreign key constraints gracefully if the doctor has existing appointments.

---

### Story 5: Monthly Appointment Statistics via Stored Procedure
**Title:**
_As an admin, I want to run a stored procedure in MySQL CLI to get the number of appointments per month, so that I can track clinic usage statistics._

**Acceptance Criteria:**
1. A stored procedure exists in the MySQL database to aggregate appointments by month.
2. Executing the procedure via MySQL CLI returns accurate monthly appointment counts.
3. Months with appointments are clearly grouped and ordered chronologically.

**Priority:** Medium
**Story Points:** 3
**Notes:**
- Useful for administrative reporting and capacity planning.

---

# Patient User Stories

### Story 6: View Doctors Without Logging In
**Title:**
_As a patient, I want to view a list of doctors without logging in, so that I can explore options before registering._

**Acceptance Criteria:**
1. The public landing page or doctor directory is accessible without authentication.
2. Visitors can see doctor names, specialties, and general availability.
3. Visitors can filter or search doctors by specialty or name.

**Priority:** High
**Story Points:** 3
**Notes:**
- Sensitive contact or internal administrative details should remain hidden to unauthenticated users.

---

### Story 7: Patient Registration
**Title:**
_As a patient, I want to sign up using my email and password, so that I can create an account to book appointments._

**Acceptance Criteria:**
1. The registration form validates name, email format, phone number, and password strength.
2. Submitting valid details creates a new patient record in MySQL.
3. Duplicate email registrations are blocked with a clear error message.

**Priority:** High
**Story Points:** 3
**Notes:**
- Redirect the patient to the login page or dashboard upon successful registration.

---

### Story 8: Patient Login
**Title:**
_As a patient, I want to log into the portal, so that I can manage my bookings._

**Acceptance Criteria:**
1. Patients can log in using their registered email and password.
2. Valid credentials issue a session/JWT token and open the Patient Dashboard.
3. Failed login attempts display a user-friendly error message.

**Priority:** High
**Story Points:** 3
**Notes:**
- Ensure role-based access restricts patients to patient-specific endpoints.

---

### Story 9: Patient Logout
**Title:**
_As a patient, I want to log out of the portal, so that I can secure my account._

**Acceptance Criteria:**
1. A Logout button is accessible from the Patient Dashboard navigation bar.
2. Clicking Logout terminates the active session/token and redirects to the home/login page.
3. Browser back-navigation does not expose cached protected patient data.

**Priority:** High
**Story Points:** 2
**Notes:**
- Clear local storage tokens upon logout.

---

### Story 10: Book an Appointment
**Title:**
_As a patient, I want to log in and book an hour-long appointment to consult with a doctor, so that I can receive medical advice._

**Acceptance Criteria:**
1. Authenticated patients can select a doctor, date, and available one-hour time slot.
2. The system checks that the selected time slot is not already booked.
3. Confirming the booking saves the appointment in MySQL and displays a confirmation message.

**Priority:** High
**Story Points:** 5
**Notes:**
- Prevent booking appointments in the past or during a doctor's unavailable hours.

---

### Story 11: View Upcoming Appointments
**Title:**
_As a patient, I want to view my upcoming appointments, so that I can prepare accordingly._

**Acceptance Criteria:**
1. The Patient Dashboard displays a list of all scheduled upcoming appointments.
2. Each entry shows the doctor's name, specialty, appointment date, time, and status.
3. Past appointments are separated or clearly distinguished from upcoming ones.

**Priority:** Medium
**Story Points:** 3
**Notes:**
- Include an option to view prescriptions linked to completed appointments.

---

# Doctor User Stories

### Story 12: Doctor Login
**Title:**
_As a doctor, I want to log into the portal, so that I can manage my appointments._

**Acceptance Criteria:**
1. Doctors can log in using their registered email/username and password.
2. Successful login directs the doctor to the Doctor Dashboard.
3. Invalid login credentials display an appropriate error message.

**Priority:** High
**Story Points:** 3
**Notes:**
- Enforce doctor-level role authorization.

---

### Story 13: Doctor Logout
**Title:**
_As a doctor, I want to log out of the portal, so that I can protect my data._

**Acceptance Criteria:**
1. A Logout button is clearly displayed on the Doctor Dashboard.
2. Clicking Logout clears the authentication session/token and redirects to the login screen.
3. Unauthorized access to doctor endpoints is blocked after logout.

**Priority:** High
**Story Points:** 2
**Notes:**
- Protects sensitive patient and schedule records on shared clinic workstations.

---

### Story 14: View Appointment Calendar
**Title:**
_As a doctor, I want to view my appointment calendar, so that I can stay organized._

**Acceptance Criteria:**
1. The Doctor Dashboard displays scheduled appointments organized by date and time.
2. Doctors can filter appointments by specific dates or patient names.
3. Appointment statuses (e.g., Scheduled, Completed) are clearly visible.

**Priority:** High
**Story Points:** 5
**Notes:**
- Real-time updates should reflect newly booked or canceled appointments.

---

### Story 15: Mark Unavailability
**Title:**
_As a doctor, I want to mark my unavailability, so that patients only see available slots._

**Acceptance Criteria:**
1. Doctors can select specific dates or time slots to mark as unavailable.
2. Marked unavailable slots are immediately excluded from patient booking options.
3. Doctors can update or remove unavailability blocks if their schedule changes.

**Priority:** High
**Story Points:** 5
**Notes:**
- Warn the doctor if an existing appointment conflicts with a newly marked unavailable slot.

---

### Story 16: Update Doctor Profile
**Title:**
_As a doctor, I want to update my profile with specialization and contact information, so that patients have up-to-date information._

**Acceptance Criteria:**
1. Doctors can access an "Edit Profile" section from the Doctor Dashboard.
2. Editable fields include specialization, phone number, and clinic hours.
3. Saving changes updates the MySQL record and reflects immediately in the public doctor directory.

**Priority:** Medium
**Story Points:** 3
**Notes:**
- Validate phone number and required fields before saving updates.

---

### Story 17: View Patient Details for Upcoming Appointments
**Title:**
_As a doctor, I want to view the patient details for upcoming appointments, so that I can prepare accordingly._

**Acceptance Criteria:**
1. Clicking on an upcoming appointment displays the patient's name, contact info, and appointment notes.
2. Doctors can view prior prescriptions associated with the patient from MongoDB.
3. Only the assigned doctor can view the details of their scheduled patients.

**Priority:** Medium
**Story Points:** 3
**Notes:**
- Ensures clinical readiness and privacy compliance.
