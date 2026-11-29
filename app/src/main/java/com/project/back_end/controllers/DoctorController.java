package com.project.back_end.controllers;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Doctor;
import com.project.back_end.services.DoctorService;
import com.project.back_end.services.Service;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("${api.path}" + "doctor")
public class DoctorController {
    private final DoctorService doctorService;
    private final Service service;

    public DoctorController(DoctorService doctorService, Service service) {
        this.doctorService = doctorService;
        this.service = service;
    }

    @GetMapping("/availability/{user}/{doctorId}/{date}/{token}")
    public ResponseEntity<?> getDoctorAvailability(@PathVariable String user, @PathVariable Long doctorId, @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date, @PathVariable String token) {
        ResponseEntity<Map<String, String>> valid = service.validateToken(token, user);
        if (valid.getStatusCode().isError()) return valid;
        Map<String, Object> res = new HashMap<>();
        res.put("availability", doctorService.getDoctorAvailability(doctorId, date));
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getDoctor() {
        Map<String, Object> res = new HashMap<>();
        res.put("doctors", doctorService.getDoctors());
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @PostMapping("/{token}")
    public ResponseEntity<Map<String, String>> saveDoctor(@PathVariable String token, @RequestBody Doctor doctor) {
        ResponseEntity<Map<String, String>> valid = service.validateToken(token, "admin");
        if (valid.getStatusCode().isError()) return valid;
        Map<String, String> res = new HashMap<>();
        int status = doctorService.saveDoctor(doctor);
        if (status == 1) {
            res.put("message", "Doctor added");
            return new ResponseEntity<>(res, HttpStatus.CREATED);
        } else if (status == -1) {
            res.put("message", "Doctor already exists");
            return new ResponseEntity<>(res, HttpStatus.CONFLICT);
        }
        res.put("message", "Error saving doctor");
        return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> doctorLogin(@RequestBody Login login) {
        return doctorService.validateDoctor(login);
    }

    @PutMapping("/{token}")
    public ResponseEntity<Map<String, String>> updateDoctor(@PathVariable String token, @RequestBody Doctor doctor) {
        ResponseEntity<Map<String, String>> valid = service.validateToken(token, "admin");
        if (valid.getStatusCode().isError()) return valid;
        Map<String, String> res = new HashMap<>();
        int status = doctorService.updateDoctor(doctor);
        if (status == 1) {
            res.put("message", "Doctor updated");
            return new ResponseEntity<>(res, HttpStatus.OK);
        } else if (status == -1) {
            res.put("message", "Doctor not found");
            return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
        }
        res.put("message", "Error updating doctor");
        return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @DeleteMapping("/{id}/{token}")
    public ResponseEntity<Map<String, String>> deleteDoctor(@PathVariable long id, @PathVariable String token) {
        ResponseEntity<Map<String, String>> valid = service.validateToken(token, "admin");
        if (valid.getStatusCode().isError()) return valid;
        Map<String, String> res = new HashMap<>();
        int status = doctorService.deleteDoctor(id);
        if (status == 1) {
            res.put("message", "Doctor deleted");
            return new ResponseEntity<>(res, HttpStatus.OK);
        } else if (status == -1) {
            res.put("message", "Doctor not found");
            return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
        }
        res.put("message", "Error deleting doctor");
        return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @GetMapping("/filter/{name}/{time}/{speciality}")
    public ResponseEntity<Map<String, Object>> filter(@PathVariable String name, @PathVariable String time, @PathVariable String speciality) {
        return new ResponseEntity<>(service.filterDoctor(name, speciality, time), HttpStatus.OK);
    }
}
