package com.healthcare.medVault.controller;

import com.healthcare.medVault.dao.DoctorRepo;
import com.healthcare.medVault.dto.AppointmentDTO;
import com.healthcare.medVault.model.*;
import com.healthcare.medVault.service.implementation.AdminServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.MalformedURLException;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminController {

    @Autowired
    private AdminServiceImpl adminService;
    @Autowired
    DoctorRepo doctorRepo;

    @PostMapping("/add/patient")
    public ResponseEntity<?> addPatient(@RequestHeader("Authorization") String authHeader,
                                        @RequestBody Patient patient) {
        return adminService.addPatient(authHeader, patient);
    }

    @PostMapping("/add/doctor")
    public ResponseEntity<?> addDoctor(@RequestHeader("Authorization") String authHeader,
                                       @RequestBody Doctor doctor) {
        return adminService.addDoctor(authHeader, doctor);
    }

    @PutMapping("/update/user/{userId}")
    public ResponseEntity<?> updateUser(@RequestHeader("Authorization") String authHeader,
                                        @PathVariable Long userId,
                                        @RequestBody User updatedUser) {
        return adminService.updateUser(authHeader, userId, updatedUser);
    }

    @PutMapping("/update/patient/{patientId}")
    public ResponseEntity<?> updatePatient(@RequestHeader("Authorization") String authHeader,
                                           @PathVariable Long patientId,
                                           @RequestBody Patient updatedPatient) {
        return adminService.updatePatient(authHeader, patientId, updatedPatient);
    }

    @PutMapping("/update/doctor/{doctorId}")
    public ResponseEntity<?> updateDoctor(@RequestHeader("Authorization") String authHeader,
                                          @PathVariable Long doctorId,
                                          @RequestBody Doctor updatedDoctor) {
        return adminService.updateDoctor(authHeader, doctorId, updatedDoctor);
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<Doctor>> getAllDoctors(@RequestHeader("Authorization") String authHeader) {
        return adminService.getAllDoctors(authHeader);
    }

    @GetMapping("/patients")
    public ResponseEntity<List<Patient>> getAllPatients(@RequestHeader("Authorization") String authHeader) {
        return adminService.getAllPatients(authHeader);
    }

    @DeleteMapping("/delete/doctor/{doctorId}")
    public ResponseEntity<?> deleteDoctor(@RequestHeader("Authorization") String authHeader,
                                          @PathVariable Long doctorId) {
        return adminService.deleteDoctor(authHeader, doctorId);
    }

    @DeleteMapping("/delete/patient/{patientId}")
    public ResponseEntity<?> deletePatient(@RequestHeader("Authorization") String authHeader,
                                           @PathVariable Long patientId) {
        return adminService.deletePatient(authHeader, patientId);
    }

    @GetMapping("/search/patients")
    public ResponseEntity<List<Patient>> searchPatients(@RequestHeader("Authorization") String authHeader,
                                                        @RequestParam String name) {
        return adminService.searchPatientsByName(authHeader, name);
    }

    @GetMapping("/search/doctors")
    public ResponseEntity<List<Doctor>> searchDoctors(@RequestHeader("Authorization") String authHeader,
                                                      @RequestParam String name) {
        return adminService.searchDoctorsByName(authHeader, name);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<PendingRegistration>> getAllPendingRegistrations(
            @RequestHeader("Authorization") String authHeader) {
        return adminService.getAllPendingRegistrations(authHeader);
    }

    @PostMapping("/register/approve/{id}")
    public ResponseEntity<String> approveRegistration(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id) {
        return adminService.approveRegistration(authHeader, id);
    }

    @DeleteMapping("/register/reject/{id}")
    public ResponseEntity<?> rejectRegistration(@RequestHeader("Authorization") String authHeader,
                                                @PathVariable Long id) {
        return adminService.rejectRegistration(authHeader, id);
    }

    @GetMapping("/logs")
    public ResponseEntity<List<LogData>> getAllLogs() {
        return adminService.getLogData();
    }

    @GetMapping("/doctors/pending")
    public ResponseEntity<List<Doctor>> getPendingDoctors(@RequestHeader("Authorization") String authHeader) {
        return adminService.getPendingDoctors(authHeader);
    }

    @PostMapping("/doctors/approve/{id}")
    public ResponseEntity<String> approveDoctor(@RequestHeader("Authorization") String authHeader,
                                                @PathVariable Long id,
                                                @RequestParam String message) {
        return adminService.approveDoctor(authHeader, id, message);
    }

    @PostMapping("/doctors/reject/{id}")
    public ResponseEntity<String> rejectDoctor(@RequestHeader("Authorization") String authHeader,
                                               @PathVariable Long id,
                                               @RequestParam String message) {
        return adminService.rejectDoctor(authHeader, id, message);
    }

    @GetMapping("/doctors/certificate/view/{doctorId}/{type}")
    public ResponseEntity<Resource> viewDoctorDocument(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long doctorId,
            @PathVariable String type) throws MalformedURLException {
        return adminService.viewDoctorDocument(authHeader, doctorId, type);
    }


    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentDTO>> getAllAppointments(
            @RequestHeader("Authorization") String authHeader) {
        return adminService.getAllAppointments(authHeader);
    }





























}
