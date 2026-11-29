package com.project.back_end.controllers;

import com.project.back_end.models.Appointment;
import com.project.back_end.services.AppointmentService;
import com.project.back_end.services.Service;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {
    private final AppointmentService appointmentService;
    private final Service service;

    public AppointmentController(AppointmentService appointmentService, Service service) {
        this.appointmentService = appointmentService;
        this.service = service;
    }

    @GetMapping("/{date}/{patientName}/{token}")
    public ResponseEntity<?> getAppointments(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date, @PathVariable String patientName, @PathVariable String token) {
        ResponseEntity<Map<String, String>> valid = service.validateToken(token, "doctor");
        if (valid.getStatusCode().isError()) return valid;
        return new ResponseEntity<>(appointmentService.getAppointment(patientName, date, token), HttpStatus.OK);
    }

    @PostMapping("/{token}")
    public ResponseEntity<Map<String, String>> bookAppointment(@PathVariable String token, @RequestBody Appointment appointment) {
        ResponseEntity<Map<String, String>> valid = service.validateToken(token, "patient");
        if (valid.getStatusCode().isError()) return valid;
        Map<String, String> res = new HashMap<>();
        int status = service.validateAppointment(appointment);
        if (status == -1) {
            res.put("message", "Doctor not found");
            return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
        } else if (status == 0) {
            res.put("message", "Slot unavailable");
            return new ResponseEntity<>(res, HttpStatus.CONFLICT);
        }
        appointmentService.bookAppointment(appointment);
        res.put("message", "Appointment booked");
        return new ResponseEntity<>(res, HttpStatus.CREATED);
    }

    @PutMapping("/{token}")
    public ResponseEntity<Map<String, String>> updateAppointment(@PathVariable String token, @RequestBody Appointment appointment) {
        ResponseEntity<Map<String, String>> valid = service.validateToken(token, "patient");
        if (valid.getStatusCode().isError()) return valid;
        return appointmentService.updateAppointment(appointment);
    }

    @DeleteMapping("/{id}/{token}")
    public ResponseEntity<Map<String, String>> cancelAppointment(@PathVariable long id, @PathVariable String token) {
        ResponseEntity<Map<String, String>> valid = service.validateToken(token, "patient");
        if (valid.getStatusCode().isError()) return valid;
        return appointmentService.cancelAppointment(id, token);
    }
}
