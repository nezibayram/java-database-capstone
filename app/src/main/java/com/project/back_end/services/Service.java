package com.project.back_end.services;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Admin;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AdminRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@org.springframework.stereotype.Service
public class Service {
    private final TokenService tokenService;
    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final DoctorService doctorService;
    private final PatientService patientService;

    public Service(TokenService tokenService, AdminRepository adminRepository, DoctorRepository doctorRepository, PatientRepository patientRepository, DoctorService doctorService, PatientService patientService) {
        this.tokenService = tokenService;
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.doctorService = doctorService;
        this.patientService = patientService;
    }

    public ResponseEntity<Map<String, String>> validateToken(String token, String user) {
        Map<String, String> response = new HashMap<>();
        if (!tokenService.validateToken(token, user)) {
            response.put("message", "Invalid or expired token");
            return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
        }
        response.put("message", "Valid token");
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    public ResponseEntity<Map<String, String>> validateAdmin(Admin receivedAdmin) {
        Map<String, String> response = new HashMap<>();
        Admin admin = adminRepository.findByUsername(receivedAdmin.getUsername());
        if (admin == null || !admin.getPassword().equals(receivedAdmin.getPassword())) {
            response.put("message", "Invalid credentials");
            return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
        }
        response.put("token", tokenService.generateToken(admin.getUsername()));
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    public Map<String, Object> filterDoctor(String name, String specialty, String time) {
        boolean hasName = name != null && !name.isEmpty() && !"null".equalsIgnoreCase(name);
        boolean hasSpec = specialty != null && !specialty.isEmpty() && !"null".equalsIgnoreCase(specialty);
        boolean hasTime = time != null && !time.isEmpty() && !"null".equalsIgnoreCase(time);
        if (hasName && hasSpec && hasTime) return doctorService.filterDoctorsByNameSpecilityandTime(name, specialty, time);
        if (hasName && hasTime) return doctorService.filterDoctorByNameAndTime(name, time);
        if (hasName && hasSpec) return doctorService.filterDoctorByNameAndSpecility(name, specialty);
        if (hasSpec && hasTime) return doctorService.filterDoctorByTimeAndSpecility(specialty, time);
        if (hasName) return doctorService.findDoctorByName(name);
        if (hasSpec) return doctorService.filterDoctorBySpecility(specialty);
        if (hasTime) return doctorService.filterDoctorsByTime(time);
        Map<String, Object> map = new HashMap<>();
        map.put("doctors", doctorService.getDoctors());
        return map;
    }

    public int validateAppointment(Appointment appointment) {
        Optional<Doctor> docOpt = doctorRepository.findById(appointment.getDoctor().getId());
        if (docOpt.isEmpty()) return -1;
        List<String> available = doctorService.getDoctorAvailability(docOpt.get().getId(), appointment.getAppointmentTime().toLocalDate());
        String reqTime = appointment.getAppointmentTime().toLocalTime().toString();
        return available.stream().anyMatch(s -> s.startsWith(reqTime)) ? 1 : 0;
    }

    public boolean validatePatient(Patient patient) {
        return patientRepository.findByEmailOrPhone(patient.getEmail(), patient.getPhone()) == null;
    }

    public ResponseEntity<Map<String, String>> validatePatientLogin(Login login) {
        Map<String, String> response = new HashMap<>();
        Patient patient = patientRepository.findByEmail(login.getEmail());
        if (patient == null || !patient.getPassword().equals(login.getPassword())) {
            response.put("message", "Invalid credentials");
            return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
        }
        response.put("token", tokenService.generateToken(patient.getEmail()));
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    public ResponseEntity<Map<String, Object>> filterPatient(String condition, String name, String token) {
        String email = tokenService.extractIdentifier(token);
        Patient patient = patientRepository.findByEmail(email);
        if (patient == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Patient not found");
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
        boolean hasCond = condition != null && !condition.isEmpty() && !"null".equalsIgnoreCase(condition);
        boolean hasName = name != null && !name.isEmpty() && !"null".equalsIgnoreCase(name);
        if (hasCond && hasName) return patientService.filterByDoctorAndCondition(condition, name, patient.getId());
        if (hasCond) return patientService.filterByCondition(condition, patient.getId());
        if (hasName) return patientService.filterByDoctor(name, patient.getId());
        return patientService.getPatientAppointment(patient.getId(), token);
    }
}
