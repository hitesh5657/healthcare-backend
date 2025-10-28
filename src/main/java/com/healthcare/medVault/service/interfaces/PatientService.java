package com.healthcare.medVault.service.interfaces;

import com.healthcare.medVault.dto.PatientHistoryRequestDTO;
import com.healthcare.medVault.dto.PatientResponse;
import com.healthcare.medVault.dto.SlotResponse;
import com.healthcare.medVault.enums.Intensity;
import com.healthcare.medVault.model.PatientHistory;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

public interface PatientService {

    ResponseEntity<?> getDashboard(HttpServletRequest request);

    ResponseEntity<?> getProfile(HttpServletRequest request);

    ResponseEntity<?> updateProfile(HttpServletRequest request,
                                    PatientResponse updatedDto,
                                    MultipartFile governmentId);

    ResponseEntity<?> checkProfileCompletion(HttpServletRequest request);

    ResponseEntity<?> setPassword(HttpServletRequest request, String newPassword);

    ResponseEntity<?> searchDoctors(String keyword);

    ResponseEntity<?> getDoctorSlots(Long doctorId, String date);

    ResponseEntity<?> bookAppointment(HttpServletRequest request, Long slotId, String reason);

    ResponseEntity<?> getAppointments(HttpServletRequest request);

    ResponseEntity<?> submitFeedback(HttpServletRequest request, Long appointmentId, String feedback, Integer rating);

    ResponseEntity<?> uploadRecord(HttpServletRequest request, MultipartFile file, String recordName);

    ResponseEntity<?> getRecords(HttpServletRequest request);

    ResponseEntity<?> deleteRecord(HttpServletRequest request, Long recordId);

    ResponseEntity<?> viewRecord(HttpServletRequest request, Long recordId);

    ResponseEntity<?> getPendingRecordAccess(HttpServletRequest request);

    ResponseEntity<?> approveRecordAccess(HttpServletRequest request, Long accessId);

    ResponseEntity<?> rejectRecordAccess(HttpServletRequest request, Long accessId);

    ResponseEntity<?> rescheduleAppointment(
            HttpServletRequest request, Long appointmentId, Long newSlotId, String reason);

    ResponseEntity<?> cancelAppointment(HttpServletRequest request, Long appointmentId, String reason);

    ResponseEntity<?> getHistory(HttpServletRequest request);

    ResponseEntity<?> updateHistory(HttpServletRequest request, Long historyId, PatientHistoryRequestDTO updatedDto);

    ResponseEntity<?> addHistory(HttpServletRequest request, PatientHistoryRequestDTO dto);

    ResponseEntity<?> deleteHistory(HttpServletRequest request, Long historyId);

    ResponseEntity<?> getPendingDoctorRequests(HttpServletRequest request);

    ResponseEntity<?> approveHistoryRequest(HttpServletRequest request, Long requestId, int accessHours);

    ResponseEntity<?> rejectHistoryRequest(HttpServletRequest request, Long requestId);

    ResponseEntity<?> sendEmergency(HttpServletRequest request, String problem, Intensity intensity, String message, String location);

    ResponseEntity<?> getPatientEmergencies(HttpServletRequest request);






}
