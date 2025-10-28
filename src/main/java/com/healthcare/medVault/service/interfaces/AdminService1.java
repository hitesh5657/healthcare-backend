//package com.healthcare.medVault.service.interfaces;
//
//import com.healthcare.medVault.model.*;
//import org.springframework.http.ResponseEntity;
//
//import java.util.List;
//
//public interface AdminService1 {
//
//
//    String addPatient(String authHeader, Patient patient);
//    String addDoctor(String authHeader, Doctor doctor);
//
//    String updateUser(String authHeader, Long userId, User updatedUser);
//    String updatePatient(String authHeader, Long patientId, Patient updatedPatient);
//    String updateDoctor(String authHeader, Long doctorId, Doctor updatedDoctor);
//
//    List<Doctor> getAllDoctors(String authHeader);
//    List<Patient> getAllPatients(String authHeader);
//
//    String deleteDoctor(String authHeader, Long doctorId);
//    String deletePatient(String authHeader, Long patientId);
//
//    List<Patient> searchPatientsByName(String authHeader, String name);
//    List<Doctor> searchDoctorsByName(String authHeader, String name);
//
//    ResponseEntity<List<PendingRegistration>> getAllPendingRegistrations(String authHeader);
//    ResponseEntity<String> approveRegistration(String authHeader, Long id);
//    String rejectRegistration(String authHeader, Long id);
//    ResponseEntity<List<LogData>> getLogData();
//
//    ResponseEntity<List<Doctor>> getPendingDoctors(String authHeader);
//    ResponseEntity<String> approveDoctor(String authHeader, Long id, String message);
//    ResponseEntity<String> rejectDoctor(String authHeader, Long id, String message);
//
//
//
//
//}
