package com.healthcare.medVault.controller;

import com.healthcare.medVault.dto.DoctorResponse;
import com.healthcare.medVault.dto.PasswordRequest;
import com.healthcare.medVault.dto.SlotRequest;
import com.healthcare.medVault.service.implementation.DoctorServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/doctor")
@CrossOrigin
public class DoctorController {

    @Autowired
    private DoctorServiceImpl doctorService;

    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard(HttpServletRequest request) {
        return doctorService.getDashboard(request);
    }


    @PostMapping("/set-password")
    public ResponseEntity<?> setPassword(HttpServletRequest request,
                                         @RequestBody PasswordRequest req) {
        return doctorService.setPassword(request, req.getNewPassword());
    }


    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(HttpServletRequest request) {
        return doctorService.getProfile(request);
    }



//    @PutMapping("/update-profile")
//    public ResponseEntity<?> updateProfile(
//            HttpServletRequest request,
//            @ModelAttribute DoctorResponse updatedDto,
//            @RequestParam(value = "doctorCertificate", required = false) MultipartFile doctorCertificate,
//            @RequestParam(value = "governmentId", required = false) MultipartFile governmentId) {
//        return doctorService.updateProfile(request, updatedDto, doctorCertificate, governmentId);
//    }

    @PutMapping("/update-profile")
    public ResponseEntity<?> updateProfile(
            HttpServletRequest request,
            @ModelAttribute DoctorResponse updatedDto,
            @RequestParam(value = "doctorCertificate", required = false) MultipartFile doctorCertificate,
            @RequestParam(value = "governmentId", required = false) MultipartFile governmentId) {

        return doctorService.updateProfile(request, updatedDto, doctorCertificate, governmentId);
    }



    @GetMapping("/check-profile-completion")
    public ResponseEntity<?> checkProfileCompletion(HttpServletRequest request) {
        return doctorService.checkProfileCompletion(request);
    }

    @PostMapping("/create-slots")
    public ResponseEntity<?> createSlots(HttpServletRequest request,
                                         @RequestBody SlotRequest slotRequest) {
        return doctorService.createSlots(request, slotRequest);
    }

    @GetMapping("/slots")
    public ResponseEntity<?> getActiveSlots(
            HttpServletRequest request,
            @RequestParam(required = false) String date) { // optional filter by date
        return doctorService.getActiveSlots(request, date);
    }

    @GetMapping("/appointments")
    public ResponseEntity<?> getBookedAppointments(
            HttpServletRequest request,
            @RequestParam(required = false) String date) { // optional filter by date
        return doctorService.getBookedAppointments(request, date);
    }

    @PutMapping("/appointments/{appointmentId}/status")
    public ResponseEntity<?> updateAppointmentStatus(
            @PathVariable Long appointmentId,
            @RequestBody Map<String, String> payload) {
        String status = payload.get("status");
        return doctorService.updateAppointmentStatus(appointmentId, status);
    }

    @PutMapping("/slots/{slotId}/status")
    public ResponseEntity<?> updateSlotStatus(HttpServletRequest request,
                                              @PathVariable Long slotId,
                                              @RequestBody Map<String, String> payload) {
        String newStatus = payload.get("status");
        return doctorService.updateSlotStatus(request, slotId, newStatus);
    }

    @DeleteMapping("/slots/{slotId}")
    public ResponseEntity<?> deleteSlot(HttpServletRequest request,
                                        @PathVariable Long slotId) {
        return doctorService.deleteSlot(request, slotId);
    }

    @GetMapping("/appointments/feedback")
    public ResponseEntity<?> getDoctorFeedback(HttpServletRequest request) {
        return doctorService.getDoctorFeedback(request);
    }

    @PostMapping("/patients/{patientId}/medical-records/request")
    public ResponseEntity<?> requestMedicalRecord(
            HttpServletRequest request,
            @PathVariable Long patientId,
            @RequestParam int accessDays) {
        return doctorService.requestMedicalRecordForConfirmedPatient(request, patientId, accessDays);
    }

    // View all approved medical records for a patient
    @GetMapping("/patients/{patientId}/medical-records")
    public ResponseEntity<?> getPatientMedicalRecords(
            HttpServletRequest request,
            @PathVariable Long patientId) {
        return doctorService.getApprovedMedicalRecords(request, patientId);
    }

    @GetMapping("/medical-records/{recordId}/view")
    public ResponseEntity<?> viewMedicalRecord(
            HttpServletRequest request,
            @PathVariable Long recordId) {
        return doctorService.viewApprovedRecord(request, recordId);
    }



    @PostMapping("/patients/{patientId}/history/request")
    public ResponseEntity<?> requestPatientHistory(
            HttpServletRequest request,
            @PathVariable Long patientId) {
        return doctorService.requestPatientHistoryAccess(request, patientId);
    }

    @GetMapping("/patients/{patientId}/histories")
    public ResponseEntity<?> getApprovedPatientHistories(
            HttpServletRequest request,
            @PathVariable Long patientId) {
        return doctorService.getApprovedPatientHistories(request, patientId);
    }

    @GetMapping("/history/requests/pending")
    public ResponseEntity<?> getPendingHistoryRequests(HttpServletRequest request) {
        return doctorService.getDoctorPendingHistoryRequests(request);
    }

    @GetMapping("/emergencies")
    public ResponseEntity<?> getEmergencyAlerts(HttpServletRequest request) {
        return doctorService.getEmergencyAlerts(request);
    }

    @PostMapping("/emergency/accept/{id}")
    public ResponseEntity<?> acceptEmergency(HttpServletRequest request,
                                             @PathVariable("id") Long emergencyId) {
        return doctorService.acceptEmergency(request, emergencyId);
    }

    @GetMapping("/emergencies/accepted")
    public ResponseEntity<?> getAcceptedEmergencies(HttpServletRequest request) {
        return doctorService.getAcceptedEmergencies(request);
    }














}











