package com.healthcare.medVault.controller;

import com.healthcare.medVault.dto.EmergencyRequestDTO;
import com.healthcare.medVault.dto.PasswordRequest;
import com.healthcare.medVault.dto.PatientHistoryRequestDTO;
import com.healthcare.medVault.dto.PatientResponse;
import com.healthcare.medVault.enums.Intensity;
import com.healthcare.medVault.model.PatientHistory;
import com.healthcare.medVault.service.implementation.PatientServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/patient")
@CrossOrigin
public class PatientController {

    @Autowired
    private PatientServiceImpl patientService;

    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard(HttpServletRequest request) {
        return patientService.getDashboard(request);
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(HttpServletRequest request) {
        return patientService.getProfile(request);
    }

    @PutMapping("/update-profile")
    public ResponseEntity<?> updateProfile(
            HttpServletRequest request,
            @ModelAttribute PatientResponse updatedDto,
            @RequestParam(value = "governmentId", required = false) MultipartFile governmentId) {
        return patientService.updateProfile(request, updatedDto, governmentId);
    }

    @GetMapping("/check-profile-completion")
    public ResponseEntity<?> checkProfileCompletion(HttpServletRequest request) {
        return patientService.checkProfileCompletion(request);
    }


    @PostMapping("/set-password")
    public ResponseEntity<?> setPassword(HttpServletRequest request,
                                         @RequestBody PasswordRequest req) {
        return patientService.setPassword(request, req.getNewPassword());
    }

    @GetMapping("/search-doctors")
    public ResponseEntity<?> searchDoctors(@RequestParam(required = false) String keyword) {
        return patientService.searchDoctors(keyword);
    }

    @GetMapping("/doctor/{doctorId}/slots")
    public ResponseEntity<?> getDoctorSlots(@PathVariable Long doctorId,
                                            @RequestParam(required = false) String date) {
        return patientService.getDoctorSlots(doctorId, date);
    }

    @PostMapping("/book-appointment/{slotId}")
    public ResponseEntity<?> bookAppointment(HttpServletRequest request,
                                             @PathVariable Long slotId,
                                             @RequestParam String reason) {
        return patientService.bookAppointment(request, slotId, reason);
    }

    @GetMapping("/appointments")
    public ResponseEntity<?> getAppointments(HttpServletRequest request) {
        return patientService.getAppointments(request);
    }


    @PostMapping("/appointments/{appointmentId}/feedback")
    public ResponseEntity<?> submitFeedback(HttpServletRequest request,
                                            @PathVariable Long appointmentId,
                                            @RequestParam String feedback,
                                            @RequestParam(required = false) Integer rating) {
        return patientService.submitFeedback(request, appointmentId, feedback, rating);
    }

    @PostMapping("/records")
    public ResponseEntity<?> uploadRecord(HttpServletRequest request,
                                          @RequestParam("file") MultipartFile file,
                                          @RequestParam("name") String name) {
        return patientService.uploadRecord(request, file, name);
    }

    @GetMapping("/records")
    public ResponseEntity<?> getRecords(HttpServletRequest request) {
        return patientService.getRecords(request);
    }

    @DeleteMapping("/records/{recordId}")
    public ResponseEntity<?> deleteRecord(HttpServletRequest request, @PathVariable Long recordId) {
        return patientService.deleteRecord(request, recordId);
    }

    @GetMapping("/records/{recordId}/view")
    public ResponseEntity<?> viewRecord(HttpServletRequest request,
                                        @PathVariable Long recordId) {
        return patientService.viewRecord(request, recordId);
    }

    @GetMapping("/records/pending-access")
    public ResponseEntity<?> getPendingAccess(HttpServletRequest request) {
        return patientService.getPendingRecordAccess(request);
    }

    @PostMapping("/records/access/{accessId}/approve")
    public ResponseEntity<?> approveAccess(HttpServletRequest request, @PathVariable Long accessId) {
        return patientService.approveRecordAccess(request, accessId);
    }

    @PostMapping("/records/access/{accessId}/reject")
    public ResponseEntity<?> rejectAccess(HttpServletRequest request, @PathVariable Long accessId) {
        return patientService.rejectRecordAccess(request, accessId);
    }

    @PutMapping("/appointments/{appointmentId}/reschedule")
    public ResponseEntity<?> rescheduleAppointment(
            HttpServletRequest request,
            @PathVariable Long appointmentId,
            @RequestParam Long newSlotId,
            @RequestParam String reason) { // add reason param
        return patientService.rescheduleAppointment(request, appointmentId, newSlotId, reason);
    }

    @PutMapping("/appointments/{appointmentId}/cancel")
    public ResponseEntity<?> cancelAppointment(
            HttpServletRequest request,
            @PathVariable Long appointmentId,
            @RequestParam String reason) {
        return patientService.cancelAppointment(request, appointmentId, reason);
    }


    @PostMapping("/history")
    public ResponseEntity<?> addHistory(HttpServletRequest request,
                                        @RequestBody PatientHistoryRequestDTO dto) {
        System.out.println("Received DTO: " + dto);
        return patientService.addHistory(request, dto);
    }

    @GetMapping("/history")
    public ResponseEntity<?> getHistory(HttpServletRequest request) {
        return patientService.getHistory(request);
    }

    @PutMapping("/history/{historyId}")
    public ResponseEntity<?> updateHistory(HttpServletRequest request,
                                           @PathVariable Long historyId,
                                           @RequestBody PatientHistoryRequestDTO updatedDto) {
        return patientService.updateHistory(request, historyId, updatedDto);
    }

    @DeleteMapping("/history/{historyId}")
    public ResponseEntity<?> deleteHistory(HttpServletRequest request,
                                           @PathVariable Long historyId) {
        return patientService.deleteHistory(request, historyId);
    }


    @GetMapping("/history/requests")
    public ResponseEntity<?> getPendingHistoryRequests(HttpServletRequest request) {
        return patientService.getPendingDoctorRequests(request);
    }

    @PostMapping("/history/requests/{requestId}/approve")
    public ResponseEntity<?> approveHistoryRequest(
            HttpServletRequest request,
            @PathVariable Long requestId) {
        int accessHours = 24;
        return patientService.approveHistoryRequest(request, requestId, accessHours);
    }

    @PostMapping("/history/requests/{requestId}/reject")
    public ResponseEntity<?> rejectHistoryRequest(
            HttpServletRequest request,
            @PathVariable Long requestId) {
        return patientService.rejectHistoryRequest(request, requestId);
    }

    @PostMapping("/emergency")
    public ResponseEntity<?> sendEmergency(
            HttpServletRequest request,
            @RequestBody EmergencyRequestDTO dto) {
        return patientService.sendEmergency(request, dto.getProblem(), dto.getIntensity(), dto.getMessage(), dto.getLocation()
        );
    }

    @GetMapping("/emergencies")
    public ResponseEntity<?> getPatientEmergencies(HttpServletRequest request) {
        return patientService.getPatientEmergencies(request);
    }










}
