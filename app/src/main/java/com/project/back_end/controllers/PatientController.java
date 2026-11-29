package com.project.back_end.controllers;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Patient;
import com.project.back_end.services.PatientService;
import com.project.back_end.services.Service;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/patient")
public class PatientController {
    private final PatientService patientService;
    private final Service service;

    public PatientController(PatientService patientService, Service service) {
        this.patientService = patientService;
        this.service = service;
    }

    @GetMapping("/{token}")
    public ResponseEntity<?> getPatient(@PathVariable String token) {
        ResponseEntity<Map<String, String>> valid = service.validateToken(token, "patient");
        if (valid.getStatusCode().isError()) return valid;
        return patientService.getPatientDetails(token);
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> createPatient(@RequestBody Patient patient) {
        Map<String, String> res = new HashMap<>();
        if (!service.validatePatient(patient)) {
            res.put("message", "Patient with email id or phone no already exist");
            return new ResponseEntity<>(res, HttpStatus.CONFLICT);
        }
        int created = patientService.createPatient(patient);
        if (created == 1) {
            res.put("message", "Signup successful");
            return new ResponseEntity<>(res, HttpStatus.CREATED);
        }
        res.put("message", "Internal server error");
        return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Login login) {
        return service.validatePatientLogin(login);
    }

    @GetMapping("/{id}/{token}")
    public ResponseEntity<?> getPatientAppointment(@PathVariable Long id, @PathVariable String token) {
        ResponseEntity<Map<String, String>> valid = service.validateToken(token, "patient");
        if (valid.getStatusCode().isError()) return valid;
        return patientService.getPatientAppointment(id, token);
    }

    @GetMapping("/filter/{condition}/{name}/{token}")
    public ResponseEntity<?> filterPatientAppointment(@PathVariable String condition, @PathVariable String name, @PathVariable String token) {
        ResponseEntity<Map<String, String>> valid = service.validateToken(token, "patient");
        if (valid.getStatusCode().isError()) return valid;
        return service.filterPatient(condition, name, token);
    }
}
