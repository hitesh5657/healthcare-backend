package com.healthcare.medVault.service.implementation;

import com.healthcare.medVault.dao.*;
import com.healthcare.medVault.dto.DashboardResponse;
import com.healthcare.medVault.dto.DoctorResponse;
import com.healthcare.medVault.dto.SlotRequest;
import com.healthcare.medVault.enums.AppointmentStatus;
import com.healthcare.medVault.enums.ApprovalStatus;
import com.healthcare.medVault.enums.SlotStatus;
import com.healthcare.medVault.model.*;
import com.healthcare.medVault.service.interfaces.DoctorService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import static java.util.Arrays.stream;

@Service
public class DoctorServiceImpl implements DoctorService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private DoctorRepo doctorRepo;

    @Autowired
    private DoctorSlotRepo doctorSlotRepo;

    @Autowired
    private AppointmentRepo appointmentRepo;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private MedicalRecordRepo medicalRecordRepo;

    @Autowired
    private PatientRepo patientRepo;

    @Autowired
    private MedicalRecordAccessRepo medicalRecordAccessRepo;

    @Autowired
    private DoctorHistoryAccessRepo doctorHistoryAccessRepo;

    @Autowired
    private PatientHistoryRepo patientHistoryRepo;

    @Autowired
    private EmergencyRepo emergencyRepo;


    @Override
    public ResponseEntity<?> getDashboard(HttpServletRequest request) {
        String email = request.getUserPrincipal().getName();
        User user = userRepo.findByEmailIgnoreCase(email);

        DashboardResponse response = new DashboardResponse();

        if (user == null) {
            response.setMessage("User not found!");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        if (user.isFirstLogin()) {
            response.setFirstLogin(true);
            response.setMessage("First login detected. Please set a new password.");
        } else {
            response.setFirstLogin(false);
            response.setMessage("Welcome " + user.getEmail());
            Doctor doctor = doctorRepo.findByUserId(user.getId()).orElse(null);
            response.setDoctor(doctor);
        }

        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<?> setPassword(HttpServletRequest request, String newPassword) {
        String email = request.getUserPrincipal().getName();
        User user = userRepo.findByEmailIgnoreCase(email);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "User not found!"));
        }

        if (!user.isFirstLogin()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Password already set."));
        }

        user.setPassword(newPassword);
        user.setFirstLogin(false);
        userRepo.save(user);

        return ResponseEntity.ok(Map.of("message", "Password set successfully! Please login again."));
    }

    @Override
    public ResponseEntity<?> getProfile(HttpServletRequest request) {
        if (request.getUserPrincipal() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthenticated");
        }

        String email = request.getUserPrincipal().getName();
        User user = userRepo.findByEmailIgnoreCase(email);

        if (user == null) {
            return ResponseEntity.badRequest().body("User not found!");
        }

        Doctor doctor = doctorRepo.findByUserId(user.getId()).orElse(null);

        if (doctor == null) {
            return ResponseEntity.badRequest().body("Doctor profile not found!");
        }

        DoctorResponse dto = new DoctorResponse();
        dto.setName(doctor.getName());
        dto.setDob(doctor.getDob());
        dto.setGender(doctor.getGender());
        dto.setPhone(doctor.getPhone());
        dto.setAddress(doctor.getAddress());
        dto.setSpecialization(doctor.getSpecialization());
        dto.setConsultationFees(doctor.getConsultationFees());
        dto.setHospital(doctor.getHospital());
        dto.setExperience(doctor.getExperience());
        dto.setDoctorCertificateLink(doctor.getDoctorCertificateLink());
        dto.setGovernmentIdProofLink(doctor.getGovernmentIdProofLink());

        String picPath = doctor.getProfilePicLink();
        if (picPath == null || picPath.isEmpty()) {
            dto.setProfilePicLink("/api/doctor/file/defaults/default_profile.png");
        } else {
            dto.setProfilePicLink("/api/doctor/file/" + doctor.getId() + "/profile_pic");
        }

        return ResponseEntity.ok(dto);
    }

    @Override
    public ResponseEntity<?> updateProfile(HttpServletRequest request,
                                           DoctorResponse updatedDto,
                                           MultipartFile doctorCertificate,
                                           MultipartFile governmentId) {

        String email = request.getUserPrincipal().getName();
        User user = userRepo.findByEmailIgnoreCase(email);

        if (user == null) {
            return ResponseEntity.badRequest().body("User not found!");
        }

        Doctor doctor = doctorRepo.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Doctor profile not found!"));

        saveprofile(updatedDto, doctor);

        try {
            if (doctorCertificate != null) {
                String doctorCertLink = saveFile(doctorCertificate, doctor.getId(), "doctor_certificate");
                doctor.setDoctorCertificateLink(doctorCertLink);
            }

            if (governmentId != null) {
                String govIdLink = saveFile(governmentId, doctor.getId(), "government_id");
                doctor.setGovernmentIdProofLink(govIdLink);
            }
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Error saving files: " + e.getMessage());
        }

        if(doctor.getApprovalStatus()!=ApprovalStatus.APPROVED) {
            doctor.setApprovalStatus(ApprovalStatus.PENDING);
        }
        doctorRepo.save(doctor);

        return ResponseEntity.ok("Doctor profile updated successfully.");
    }

//    @Override
//    public ResponseEntity<?> updateProfile(HttpServletRequest request,
//                                           DoctorResponse updatedDto,
//                                           MultipartFile doctorCertificate,
//                                           MultipartFile governmentId,
//                                           MultipartFile profilePic) {
//
//        String email = request.getUserPrincipal().getName();
//        User user = userRepo.findByEmailIgnoreCase(email);
//
//        if (user == null) {
//            return ResponseEntity.badRequest().body("User not found!");
//        }
//
//        Doctor doctor = doctorRepo.findByUserId(user.getId())
//                .orElseThrow(() -> new RuntimeException("Doctor profile not found!"));
//
//        saveprofile(updatedDto, doctor);
//
//        try {
//            if (doctorCertificate != null && !doctorCertificate.isEmpty()) {
//                String doctorCertLink = saveFile(doctorCertificate, doctor.getId(), "doctor_certificate");
//                doctor.setDoctorCertificateLink(doctorCertLink);
//            }
//
//            if (governmentId != null && !governmentId.isEmpty()) {
//                String govIdLink = saveFile(governmentId, doctor.getId(), "government_id");
//                doctor.setGovernmentIdProofLink(govIdLink);
//            }
//
//            // Handle optional profile pic
//            if (profilePic != null && !profilePic.isEmpty()) {
//                String profilePicLink = saveFile(profilePic, doctor.getId(), "profile_pic");
//                doctor.setProfilePicLink(profilePicLink);
//            } else if (doctor.getProfilePicLink() == null || doctor.getProfilePicLink().isEmpty()) {
//                // Default image path (adjust to your setup)
//                doctor.setProfilePicLink("D:/medvault/uploads/defaults/default_profile.png");
//            }
//
//        } catch (IOException e) {
//            return ResponseEntity.status(500).body("Error saving files: " + e.getMessage());
//        }
//
//        if (doctor.getApprovalStatus() != ApprovalStatus.APPROVED) {
//            doctor.setApprovalStatus(ApprovalStatus.PENDING);
//        }
//
//        doctorRepo.save(doctor);
//        return ResponseEntity.ok("Doctor profile updated successfully! Pending admin approval.");
//    }


    private void saveprofile(DoctorResponse updatedDto, Doctor doctor) {
        doctor.setName(updatedDto.getName() != null ? updatedDto.getName() : doctor.getName());
        doctor.setDob(updatedDto.getDob() != null ? updatedDto.getDob() : doctor.getDob());
        doctor.setGender(updatedDto.getGender() != null ? updatedDto.getGender() : doctor.getGender());
        doctor.setPhone(updatedDto.getPhone() != null ? updatedDto.getPhone() : doctor.getPhone());
        doctor.setAddress(updatedDto.getAddress() != null ? updatedDto.getAddress() : doctor.getAddress());
        doctor.setSpecialization(updatedDto.getSpecialization() != null ? updatedDto.getSpecialization() : doctor.getSpecialization());
        doctor.setConsultationFees(updatedDto.getConsultationFees() != null ? updatedDto.getConsultationFees() : doctor.getConsultationFees());
        doctor.setHospital(updatedDto.getHospital() != null ? updatedDto.getHospital() : doctor.getHospital());
        doctor.setExperience(updatedDto.getExperience() != 0 ? updatedDto.getExperience() : doctor.getExperience());
    }

//    private String saveFile(MultipartFile file, Long doctorId, String type) throws IOException {
//        if (file == null || file.isEmpty()) return null;
//
//        String uploadDir = "D:/medvault/uploads/doctors/" + doctorId;
//        File dir = new File(uploadDir);
//        if (!dir.exists() && !dir.mkdirs()) {
//            throw new IOException("Could not create upload directory: " + uploadDir);
//        }
//
//        String filename = type + "_" + System.currentTimeMillis() + ".pdf";
//        File destFile = new File(dir, filename);
//        destFile.getParentFile().mkdirs();
//        file.transferTo(destFile);
//
//        return destFile.getAbsolutePath();
//    }

    private String saveFile(MultipartFile file, Long doctorId, String type) throws IOException {
        if (file == null || file.isEmpty()) return null;

        String uploadDir = "D:/medvault/uploads/doctors/" + doctorId;
        File dir = new File(uploadDir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Could not create upload directory: " + uploadDir);
        }

        String originalExtension = Objects.requireNonNull(file.getOriginalFilename())
                .substring(file.getOriginalFilename().lastIndexOf("."));
        String filename = type + "_" + System.currentTimeMillis() + originalExtension;

        File destFile = new File(dir, filename);
        file.transferTo(destFile);

        return destFile.getAbsolutePath();
    }


    @Override
    public ResponseEntity<?> checkProfileCompletion(HttpServletRequest request) {
        String email = request.getUserPrincipal().getName();
        Doctor doctor = doctorRepo.findByUserId(
                userRepo.findByEmailIgnoreCase(email).getId()
        ).orElse(null);

        if (doctor == null) {
            return ResponseEntity.badRequest().body("Doctor not found!");
        }

        boolean isComplete = isIsComplete(doctor);
        Map<String, Object> response = new HashMap<>();

        if (!isComplete) {
            response.put("status", "INCOMPLETE");
            response.put("message", "Profile is incomplete. Please update all required fields.");
            return ResponseEntity.ok(response);
        }

        switch (doctor.getApprovalStatus()) {
            case PENDING:
                response.put("status", "PENDING");
                response.put("message", "Your profile is under verification.");
                break;

            case REJECTED:
                response.put("status", "REJECTED");
                response.put("message", "Your profile has been rejected.");
                response.put("adminMessage", doctor.getAdminMessage());
                break;

            case APPROVED:
                response.put("status", "APPROVED");
                response.put("message", "Profile is complete and approved.");
                break;

            default:
                response.put("status", "UNKNOWN");
                response.put("message", "Unexpected status. Contact support.");
        }

        return ResponseEntity.ok(response);
    }

    private boolean isIsComplete(Doctor doctor) {
        boolean isComplete =
                doctor.getName() != null &&
                        doctor.getDob() != null &&
                        doctor.getGender() != null &&
                        doctor.getPhone() != null &&
                        doctor.getAddress() != null &&
                        doctor.getSpecialization() != null &&
                        doctor.getHospital() != null &&
                        doctor.getExperience() > 0 &&
                        doctor.getDoctorCertificateLink() != null &&
                        doctor.getGovernmentIdProofLink() != null;
        return isComplete;
    }

    @Override
    public ResponseEntity<?> createSlots(HttpServletRequest request, SlotRequest slotRequest) {
        String email = request.getUserPrincipal().getName();
        User user = userRepo.findByEmailIgnoreCase(email);

        if (user == null) return ResponseEntity.badRequest().body("User not found!");

        Doctor doctor = doctorRepo.findByUserId(user.getId()).orElse(null);
        if (doctor == null) return ResponseEntity.badRequest().body("Doctor profile not found!");

        LocalTime current = slotRequest.getStartTime();
        LocalTime end = slotRequest.getEndTime();
        int interval = slotRequest.getSlotIntervalMinutes();

        if (interval <= 0) return ResponseEntity.badRequest().body("Slot interval must be positive");

        if (end.isBefore(current) || end.equals(current)) {
            return ResponseEntity.badRequest().body("End time must be after start time");
        }

        int createdCount = 0;
        while (current.isBefore(end)) {
            LocalTime next = current.plusMinutes(interval);

            Optional<DoctorSlot> existingSlot = doctorSlotRepo
                    .findByDoctorIdAndSlotDateAndSlotTime(doctor.getId(), slotRequest.getSlotDate(), current);

            if (existingSlot.isPresent()) {
                DoctorSlot slot = existingSlot.get();
                if (slot.getStatus() == SlotStatus.INACTIVE) {
                    slot.setStatus(SlotStatus.ACTIVE);
                    doctorSlotRepo.save(slot);
                    createdCount++;
                }
            } else {
                DoctorSlot slot = new DoctorSlot();
                slot.setSlotDate(slotRequest.getSlotDate());
                slot.setSlotTime(current);
                slot.setDoctor(doctor);
                slot.setStatus(SlotStatus.ACTIVE);
                doctorSlotRepo.save(slot);
                createdCount++;
            }

            current = next;
        }

        return ResponseEntity.ok(createdCount + " slots created/activated successfully!");
    }

    @Override
    public ResponseEntity<?> getActiveSlots(HttpServletRequest request, String dateStr) {
        String email = request.getUserPrincipal().getName();
        Doctor doctor = doctorRepo.findByUserId(userRepo.findByEmailIgnoreCase(email).getId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        List<DoctorSlot> slots;

        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        if (dateStr != null) {
            LocalDate date = LocalDate.parse(dateStr);
            slots = doctorSlotRepo.findByDoctorIdAndSlotDateAndStatus(doctor.getId(), date, SlotStatus.ACTIVE)
                    .stream()
                    .filter(slot -> {
                        return !date.isEqual(today) || !slot.getSlotTime().isBefore(now);
                    })
                    .collect(Collectors.toList());;
        } else {
            slots = doctorSlotRepo.findByDoctorIdAndStatus(doctor.getId(), SlotStatus.ACTIVE)
                    .stream()
                    .filter(slot -> {
                        LocalDate slotDate = slot.getSlotDate();
                        LocalTime slotTime = slot.getSlotTime();

                        // Keep only today’s future slots and all future dates
                        return slotDate.isAfter(today) ||
                                (slotDate.isEqual(today) && !slotTime.isBefore(now));
                    })
                    .collect(Collectors.toList());;
        }

        return ResponseEntity.ok(slots);
    }

    @Override
    public ResponseEntity<?> getBookedAppointments(HttpServletRequest request, String dateStr) {
        String email = request.getUserPrincipal().getName();
        User user = userRepo.findByEmailIgnoreCase(email);

        Doctor doctor = doctorRepo.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        List<Appointment> appointments;

        if (dateStr != null && !dateStr.isEmpty()) {
            LocalDate date = LocalDate.parse(dateStr);
            appointments = appointmentRepo.findBySlot_Doctor_IdAndSlot_SlotDate(doctor.getId(), date);
        } else {
            appointments = appointmentRepo.findBySlot_Doctor_Id(doctor.getId());
        }

        List<Map<String, Object>> bookedList = appointments.stream()
                .map(a -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("appointmentId", a.getId());
                    map.put("patientName", a.getPatient().getName());
                    map.put("patientId", a.getPatient().getId());
                    map.put("slotDate", a.getSlot().getSlotDate().toString());
                    map.put("slotTime", a.getSlot().getSlotTime().toString());
                    map.put("status", a.getStatus().toString());
                    map.put("reason", a.getReason());
                    map.put("rescheduled", a.isRescheduled());
                    map.put("rescheduleReason", a.getRescheduleReason());
                    return map;
                })
                .sorted((a, b) -> {
                    int cmp = ((String)a.get("slotDate")).compareTo((String)b.get("slotDate"));
                    if (cmp != 0) return cmp;
                    return ((String)a.get("slotTime")).compareTo((String)b.get("slotTime"));
                })
                .toList();

        return ResponseEntity.ok(bookedList);
    }

    @Override
    public ResponseEntity<?> updateAppointmentStatus(Long appointmentId, String statusStr) {
        Appointment appointment = appointmentRepo.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        try {
            AppointmentStatus newStatus = AppointmentStatus.valueOf(statusStr.toUpperCase());
            appointment.setStatus(newStatus);
            appointmentRepo.save(appointment);

//            updateAppoinmentStatusMail(appointment, newStatus);

            return ResponseEntity.ok("Appointment status updated to " + newStatus);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid status: " + statusStr);
        }
    }

    private void updateAppoinmentStatusMail(Appointment appointment, AppointmentStatus newStatus) {
        String email = appointment.getPatient().getUser().getEmail();
        String patientName = appointment.getPatient().getName();
        String doctorName = appointment.getSlot().getDoctor().getName();
        String date = appointment.getSlot().getSlotDate().toString();
        String time = appointment.getSlot().getSlotTime().toString();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("MedVault - Appointment Status Update");
        message.setText(
                "Dear " + patientName + ",\n\n" +
                        "Your appointment with Dr. " + doctorName + " on " + date + " at " + time +
                        " has been updated.\n\n" +
                        "New Status: " + newStatus + "\n\n" +
                        (appointment.getReason() != null ? "Reason: " + appointment.getReason() + "\n\n" : "") +
                        "Thank you,\nMedVault Team"
        );

        mailSender.send(message);
    }

    @Override
    public ResponseEntity<?> updateSlotStatus(HttpServletRequest request, Long slotId, String newStatus) {
        String email = request.getUserPrincipal().getName();
        User user = userRepo.findByEmailIgnoreCase(email);

        if (user == null) {
            return ResponseEntity.badRequest().body("User not found!");
        }

        Doctor doctor = doctorRepo.findByUserId(user.getId()).orElse(null);
        if (doctor == null) {
            return ResponseEntity.badRequest().body("Doctor profile not found!");
        }

        DoctorSlot slot = doctorSlotRepo.findById(slotId).orElse(null);
        if (slot == null || !slot.getDoctor().getId().equals(doctor.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Slot not found or not owned by this doctor");
        }

        try {
            SlotStatus statusEnum = SlotStatus.valueOf(newStatus.toUpperCase());
            slot.setStatus(statusEnum);
            doctorSlotRepo.save(slot);
            return ResponseEntity.ok("Slot status updated to " + newStatus);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid status: " + newStatus);
        }
    }

    @Override
    public ResponseEntity<?> deleteSlot(HttpServletRequest request, Long slotId) {
        String email = request.getUserPrincipal().getName();
        User user = userRepo.findByEmailIgnoreCase(email);

        if (user == null) {
            return ResponseEntity.badRequest().body("User not found!");
        }

        Doctor doctor = doctorRepo.findByUserId(user.getId()).orElse(null);
        if (doctor == null) {
            return ResponseEntity.badRequest().body("Doctor profile not found!");
        }

        DoctorSlot slot = doctorSlotRepo.findById(slotId).orElse(null);
        if (slot == null || !slot.getDoctor().getId().equals(doctor.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Slot not found ");
        }

        List<Appointment> bookedAppointments = appointmentRepo.findBySlot(slot);

        SimpleMailMessage emailMessage = new SimpleMailMessage();

        for (Appointment appointment : bookedAppointments) {
//            emailMessage.setTo(appointment.getPatient().getUser().getEmail());
//            emailMessage.setSubject("MedVault - Appointment Cancelled");
//            emailMessage.setText(
//                    "Dear " + appointment.getPatient().getName() + ",\n\n" +
//                            "Your appointment with Dr. " + doctor.getName() + " on " + slot.getSlotDate()+
//                            " has been cancelled because the slot was removed.\n\n" +
//                            "We apologize for the inconvenience.\n\n" +
//                            "Thank you,\nMedVault Team"
//            );
//            mailSender.send(emailMessage);
            appointmentRepo.delete(appointment);
        }

        doctorSlotRepo.delete(slot);
        return ResponseEntity.ok("Slot deleted successfully");
    }

    @Override
    public ResponseEntity<?> getDoctorFeedback(HttpServletRequest request) {
        String email = request.getUserPrincipal().getName();
        User user = userRepo.findByEmailIgnoreCase(email);
        Doctor doctor = doctorRepo.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        List<Appointment> appointments = appointmentRepo
                .findBySlot_Doctor_IdAndStatus(doctor.getId(), AppointmentStatus.COMPLETED);

        List<Map<String, Object>> feedbackList = appointments.stream()
                .filter(a -> a.getFeedback() != null)
                .map(a -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("appointmentId", a.getId());
                    map.put("patientName", a.getPatient().getName());
                    map.put("feedback", a.getFeedback());
                    map.put("rating", a.getRating());
                    return map;
                })
                .toList();

        return ResponseEntity.ok(feedbackList);
    }
    

    @Override
    public ResponseEntity<?> requestMedicalRecordForConfirmedPatient(HttpServletRequest request,
                                                                     Long patientId,
                                                                     int accessDays) {
        String email = request.getUserPrincipal().getName();
        Doctor doctor = doctorRepo.findByUserId(userRepo.findByEmailIgnoreCase(email).getId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
        // Check confirmed appointments
        List<Appointment> confirmedAppointments = appointmentRepo
                .findBySlot_Doctor_IdAndStatus(doctor.getId(), AppointmentStatus.CONFIRMED)
                .stream()
                .filter(a -> a.getPatient().getId().equals(patientId))
                .toList();

        ResponseEntity<?> historyResponse = requestPatientHistoryAccess(request, patientId);

        if (confirmedAppointments.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Cannot request medical record. No confirmed appointment with this patient."));
        }
        // Fetch all patient records
        List<MedicalRecord> patientRecords = medicalRecordRepo.findByPatientId(patientId);
        if (patientRecords.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "No medical records found for this patient."));
        }
        LocalDateTime now = LocalDateTime.now();
        List<MedicalRecordAccess> activeAccesses = medicalRecordAccessRepo
                .findByDoctorAndMedicalRecord_PatientIdAndStatusIn(
                        doctor,
                        patientId,
                        List.of(ApprovalStatus.APPROVED, ApprovalStatus.PENDING)
                ).stream()
                .filter(a -> a.getExpiry() == null || a.getExpiry().isAfter(now)) // remove expired
                .toList();
        Set<Long> activeRecordIds = activeAccesses.stream()
                .map(a -> a.getMedicalRecord().getId())
                .collect(Collectors.toSet());

        List<MedicalRecordAccess> newAccesses = new ArrayList<>();


        addRequest(accessDays, patientRecords, activeRecordIds, doctor, now, newAccesses);

        if (newAccesses.isEmpty()) {
            return ResponseEntity.ok(Map.of("message", "All records already have active or pending access."));
        }

        // Save new access requests
        medicalRecordAccessRepo.saveAll(newAccesses);

        return ResponseEntity.ok(Map.of("message", "Access requests sent for records without active access."));
    }

    private void addRequest(int accessDays, List<MedicalRecord> patientRecords, Set<Long> activeRecordIds, Doctor doctor, LocalDateTime now, List<MedicalRecordAccess> newAccesses) {
        for (MedicalRecord record : patientRecords) {
            if (!activeRecordIds.contains(record.getId())) {
                MedicalRecordAccess access = new MedicalRecordAccess();
                access.setMedicalRecord(record);
                access.setDoctor(doctor);
                access.setStatus(ApprovalStatus.PENDING);
                access.setExpiry(now.plusDays(accessDays));
                newAccesses.add(access);
            }
        }
    }


    @Override
    public ResponseEntity<?> getApprovedMedicalRecords(HttpServletRequest request, Long patientId) {
        String email = request.getUserPrincipal().getName();
        Doctor doctor = doctorRepo.findByUserId(userRepo.findByEmailIgnoreCase(email).getId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        LocalDateTime now = LocalDateTime.now();

        List<MedicalRecordAccess> approvedAccesses = medicalRecordAccessRepo
                .findByMedicalRecord_PatientIdAndDoctorIdAndStatusAndExpiryAfter(
                        patientId, doctor.getId(), ApprovalStatus.APPROVED, now
                );

        List<Map<String, Object>> records = approvedAccesses.stream()
                .map(access -> {
                    MedicalRecord record = access.getMedicalRecord();
                    Map<String, Object> map = new HashMap<>();
                    map.put("recordId", record.getId());
                    map.put("name", record.getName());
                    map.put("fileLink", record.getFileLink());
                    map.put("expiry", access.getExpiry().toString());
                    return map;
                }).toList();

        return ResponseEntity.ok(records);
    }

    @Override
    public ResponseEntity<?> viewApprovedRecord(HttpServletRequest request, Long recordId) {
        String email = request.getUserPrincipal().getName();
        Optional<Doctor> doctor = doctorRepo.findByUserId(userRepo.findByEmailIgnoreCase(email).getId());

        if (doctor.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Doctor not found");
        }

        MedicalRecord record = medicalRecordRepo.findById(recordId)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        LocalDateTime now = LocalDateTime.now();
        MedicalRecordAccess access = medicalRecordAccessRepo
                .findByMedicalRecord_IdAndDoctorIdAndStatusAndExpiryAfter(
                        recordId, doctor.get().getId(), ApprovalStatus.APPROVED, now
                ).orElse(null);

        if (access == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You don’t have approved access to this record or access has expired");
        }

        File file = new File(record.getFileLink());
        if (!file.exists()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("File not found on server");
        }

        Resource resource = new FileSystemResource(file);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getName() + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(resource);
    }




    @Override
    public ResponseEntity<?> requestPatientHistoryAccess(HttpServletRequest request, Long patientId) {
        String email = request.getUserPrincipal().getName();
        Doctor doctor = doctorRepo.findByUserId(userRepo.findByEmailIgnoreCase(email).getId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        Patient patient = patientRepo.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        Optional<DoctorHistoryAccess> existing = doctorHistoryAccessRepo
                .findByDoctorIdAndPatientId(doctor.getId(), patientId);
        if(existing.isPresent()){
            return ResponseEntity.badRequest().body("Access request already sent.");
        }

        DoctorHistoryAccess access = new DoctorHistoryAccess();
        access.setDoctor(doctor);
        access.setPatient(patient);
        access.setStatus(ApprovalStatus.PENDING);
        access.setRequestedAt(LocalDateTime.now());
        doctorHistoryAccessRepo.save(access);

        return ResponseEntity.ok(Map.of("message", "Access request sent successfully."));
    }


    @Override
    public ResponseEntity<?> getApprovedPatientHistories(HttpServletRequest request, Long patientId) {
        String email = request.getUserPrincipal().getName();
        Doctor doctor = doctorRepo.findByUserId(userRepo.findByEmailIgnoreCase(email).getId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        Optional<DoctorHistoryAccess> anyAccess = doctorHistoryAccessRepo
                .findByDoctorIdAndPatientIdAndStatus(
                        doctor.getId(), patientId, ApprovalStatus.APPROVED
                );

        if (anyAccess.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You don’t have approved access to this patient.");
        }

        DoctorHistoryAccess activeAccess = doctorHistoryAccessRepo
                .findByDoctorIdAndPatientIdAndStatusAndExpiryAfter(
                        doctor.getId(), patientId, ApprovalStatus.APPROVED, LocalDateTime.now())
                .orElse(null);

        if (activeAccess == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Your previous access has expired. You can request access again.");
        }

        List<PatientHistory> histories = patientHistoryRepo.findByPatientId(patientId);
        return ResponseEntity.ok(histories);
    }


    @Override
    public ResponseEntity<?> getDoctorPendingHistoryRequests(HttpServletRequest request) {
        String email = request.getUserPrincipal().getName();
        Doctor doctor = doctorRepo.findByUserId(userRepo.findByEmailIgnoreCase(email).getId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        List<DoctorHistoryAccess> pendingRequests = doctorHistoryAccessRepo
                .findByDoctorIdAndStatus(doctor.getId(), ApprovalStatus.PENDING);

        return ResponseEntity.ok(pendingRequests);
    }

    @Override
    public ResponseEntity<?> getEmergencyAlerts(HttpServletRequest request) {
        String email = request.getUserPrincipal().getName();
        Doctor doctor = doctorRepo.findByUserId(userRepo.findByEmailIgnoreCase(email).getId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        if (doctor == null) {
            return ResponseEntity.badRequest().body("Doctor not found!");
        }

        List<EmergencyRequest> alerts = emergencyRepo.findByStatusTrueAndDoctorIsNullOrderByCreatedAtDesc();

        List<Map<String, Object>> alertMaps = alerts.stream().map(alert -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", alert.getId());
            map.put("patientName", alert.getPatient().getName()); // patient name
            map.put("problem", alert.getProblem());
            map.put("intensity", alert.getIntensity().toString());
            map.put("message", alert.getMessage());
            map.put("location", alert.getLocation());
            map.put("createdAt", alert.getCreatedAt());
            return map;
        }).toList();

        return ResponseEntity.ok(alertMaps);
//        return ResponseEntity.ok(result);
//        return ResponseEntity.ok(alerts);
    }

    @Override
    public ResponseEntity<?> acceptEmergency(HttpServletRequest request, Long emergencyId) {
        String email = request.getUserPrincipal().getName();
        Doctor doctor = doctorRepo.findByUserId(userRepo.findByEmailIgnoreCase(email).getId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        EmergencyRequest emergency = emergencyRepo.findById(emergencyId)
                .orElseThrow(() -> new RuntimeException("Emergency not found"));

        if (emergency.getDoctor() != null) {
            return ResponseEntity.badRequest().body("This emergency has already been accepted by another doctor");
        }

        emergency.setDoctor(doctor);
        emergency.setStatus(false);
        emergencyRepo.save(emergency);

//        try {
//            if (emergency.getPatient() != null && emergency.getPatient().getUser() != null
//                    && emergency.getPatient().getUser().getEmail() != null) {
//
//                SimpleMailMessage emailMessage = new SimpleMailMessage();
//                emailMessage.setTo(emergency.getPatient().getUser().getEmail());
//                emailMessage.setSubject("MedVault - Emergency Accepted by Dr. " + doctor.getName());
//                emailMessage.setText(
//                        "Dear " + emergency.getPatient().getName() + ",\n\n" +
//                                "Your emergency request has been accepted by Dr. " + doctor.getName() + ".\n" +
//                                "Problem: " + emergency.getProblem() + "\n" +
//                                "Intensity: " + emergency.getIntensity() + "\n" +
//                                (emergency.getMessage() != null ? "Message: " + emergency.getMessage() + "\n" : "") +
//                                (emergency.getLocation() != null ? "Location: " + emergency.getLocation() + "\n" : "") +
//                                "\nThe doctor will contact you shortly.\n\n" +
//                                "Thank you,\nMedVault Team"
//                );
//
//                mailSender.send(emailMessage);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }

        return ResponseEntity.ok("Emergency accepted successfully and patient notified!");
    }

    @Override
    public ResponseEntity<?> getAcceptedEmergencies(HttpServletRequest request) {
        String email = request.getUserPrincipal().getName();
        Doctor doctor = doctorRepo.findByUserId(userRepo.findByEmailIgnoreCase(email).getId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        List<EmergencyRequest> acceptedAlerts = emergencyRepo.findByDoctorOrderByCreatedAtDesc(doctor);

        List<Map<String, Object>> alertMaps = acceptedAlerts.stream().map(alert -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", alert.getId());
            map.put("patientName", alert.getPatient().getName());
            map.put("problem", alert.getProblem());
            map.put("intensity", alert.getIntensity().toString());
            map.put("message", alert.getMessage());
            map.put("location", alert.getLocation());
            map.put("createdAt", alert.getCreatedAt());
            return map;
        }).toList();

        return ResponseEntity.ok(alertMaps);
    }




}
