package com.healthcare.medVault.service.interfaces;

import com.healthcare.medVault.dto.AppointmentDTO;
import com.healthcare.medVault.model.*;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface AdminService {

    ResponseEntity<?> addPatient(String authHeader, Patient patient);

    ResponseEntity<?> addDoctor(String authHeader, Doctor doctor);

    ResponseEntity<?> updateUser(String authHeader, Long userId, User updatedUser);

    ResponseEntity<?> updatePatient(String authHeader, Long patientId, Patient updatedPatient);

    ResponseEntity<?> updateDoctor(String authHeader, Long doctorId, Doctor updatedDoctor);

    ResponseEntity<List<Doctor>> getAllDoctors(String authHeader);

    ResponseEntity<List<Patient>> getAllPatients(String authHeader);

    ResponseEntity<?> deleteDoctor(String authHeader, Long doctorId);

    ResponseEntity<?> deletePatient(String authHeader, Long patientId);

    ResponseEntity<List<Patient>> searchPatientsByName(String authHeader, String name);

    ResponseEntity<List<Doctor>> searchDoctorsByName(String authHeader, String name);

    ResponseEntity<List<PendingRegistration>> getAllPendingRegistrations(String authHeader);

    ResponseEntity<String> approveRegistration(String authHeader, Long id);

    ResponseEntity<?> rejectRegistration(String authHeader, Long id);

    ResponseEntity<List<LogData>> getLogData();

    ResponseEntity<List<Doctor>> getPendingDoctors(String authHeader);

    ResponseEntity<String> approveDoctor(String authHeader, Long id, String message);

    ResponseEntity<String> rejectDoctor(String authHeader, Long id, String message);

    ResponseEntity<Resource> viewDoctorDocument(String authHeader, Long doctorId, String type) throws Exception;

    ResponseEntity<List<AppointmentDTO>> getAllAppointments(String authHeader);
}
