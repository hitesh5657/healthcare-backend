package com.healthcare.medVault.service.interfaces;

import com.healthcare.medVault.dto.DoctorResponse;
import com.healthcare.medVault.dto.SlotRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

public interface DoctorService {

    ResponseEntity<?> getDashboard(HttpServletRequest request);

    ResponseEntity<?> setPassword(HttpServletRequest request, String newPassword);

    ResponseEntity<?> getProfile(HttpServletRequest request);

    ResponseEntity<?> updateProfile(HttpServletRequest request,
                                    DoctorResponse updatedDto,
                                    MultipartFile doctorCertificate,
                                    MultipartFile governmentId);

    ResponseEntity<?> checkProfileCompletion(HttpServletRequest request);

    ResponseEntity<?> createSlots(HttpServletRequest request, SlotRequest slotRequest);

    ResponseEntity<?> getActiveSlots(HttpServletRequest request, String dateStr);

    ResponseEntity<?> getBookedAppointments(HttpServletRequest request, String dateStr);

    ResponseEntity<?> updateAppointmentStatus(Long appointmentId, String statusStr);

    ResponseEntity<?> updateSlotStatus(HttpServletRequest request, Long slotId, String newStatus);

    ResponseEntity<?> deleteSlot(HttpServletRequest request, Long slotId);

    ResponseEntity<?> getDoctorFeedback(HttpServletRequest request);

    ResponseEntity<?> requestMedicalRecordForConfirmedPatient(HttpServletRequest request, Long patientId, int accessDays);

    ResponseEntity<?> getApprovedMedicalRecords(HttpServletRequest request, Long patientId);

    ResponseEntity<?> viewApprovedRecord(HttpServletRequest request, Long recordId);

    ResponseEntity<?> requestPatientHistoryAccess(HttpServletRequest request, Long patientId);

    ResponseEntity<?> getApprovedPatientHistories(HttpServletRequest request, Long patientId);

    ResponseEntity<?> getDoctorPendingHistoryRequests(HttpServletRequest request);

    ResponseEntity<?> getEmergencyAlerts(HttpServletRequest request);

    ResponseEntity<?> acceptEmergency(HttpServletRequest request, Long emergencyId);

    ResponseEntity<?> getAcceptedEmergencies(HttpServletRequest request);
}
