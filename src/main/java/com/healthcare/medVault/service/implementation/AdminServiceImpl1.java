//package com.healthcare.medVault.service.implementation;
//
//import com.healthcare.medVault.dao.*;
//import com.healthcare.medVault.enums.ApprovalStatus;
//import com.healthcare.medVault.enums.Role;
//import com.healthcare.medVault.jwt.JwtUtil;
//import com.healthcare.medVault.model.*;
//import com.healthcare.medVault.service.AuditService;
//import com.healthcare.medVault.service.interfaces.AdminService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.core.io.Resource;
//import org.springframework.core.io.UrlResource;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.stereotype.Service;
//
//import java.io.File;
//import java.net.MalformedURLException;
//import java.util.List;
//import java.util.Optional;
//
//@Service
//public class AdminServiceImpl1 implements AdminService {
//
//    @Autowired
//    private UserRepo userRepo;
//
//    @Autowired
//    private PatientRepo patientRepo;
//
//    @Autowired
//    private DoctorRepo doctorRepo;
//
//    @Autowired
//    private JwtUtil jwtUtil;
//
//    @Autowired
//    private JavaMailSender mailSender;
//
//    @Autowired
//    private PendingRegistrationRepo pendingRepo;
//
//    @Autowired
//    private AuditService auditService;
//
//    @Autowired
//    private LogDataRepo logDataRepo;
//
//
//    private void checkAdmin(String authHeader) {
//        String token = authHeader.substring(7); // remove "Bearer "
//        String role = jwtUtil.getRoleFromToken(token);
//        if (!role.equals("ADMIN")) {
//            throw new RuntimeException("Access denied. Admin only.");
//        }
//    }
//
//    @Override
//    public String addPatient(String authHeader, Patient patient) {
//        checkAdmin(authHeader);
//
//        User user = new User();
//        user.setEmail(patient.getUser().getEmail());
//        user.setPassword(patient.getUser().getPassword());
//        user.setRole(Role.PATIENT);
//        user.setFirstLogin(true);
//        userRepo.save(user);
//
//        patient.setUser(user);
//        System.out.println("Patient name received: " + patient.getName());
//        Patient savedPatient = patientRepo.save(patient);
//
////        try {
////            SimpleMailMessage message = new SimpleMailMessage();
////            message.setTo(user.getEmail());
////            message.setSubject("Your MedVault Account Created");
////            message.setText("Hello " + patient.getName() + ",\n\n" +
////                    "Your account has been created.\n" +
////                    "Email: " + user.getEmail() + "\n" +
////                    "Password: " + user.getPassword() + "\n\n" +
////                    "Please login and change your password.");
////            mailSender.send(message);
////        } catch (Exception e) {
////            return "Patient added, but failed to send email: " + e.getMessage();
////        }
//
//
//        auditService.logAction(savedPatient.getName(), user.getEmail(),"Patient added");
//
//        return "Patient added successfully with default password!";
//    }
//
//    @Override
//    public String addDoctor(String authHeader, Doctor doctor) {
//        checkAdmin(authHeader);
//
//        User user = new User();
//        user.setEmail(doctor.getUser().getEmail());
//        user.setPassword(doctor.getUser().getPassword());
//        user.setRole(Role.DOCTOR);
//        user.setFirstLogin(true);
//        userRepo.save(user);
//
//        doctor.setUser(user);
//        doctorRepo.save(doctor);
//
////        try {
////            SimpleMailMessage message = new SimpleMailMessage();
////            message.setTo(user.getEmail());
////            message.setSubject("Your MedVault Account Created");
////            message.setText("Hello " + doctor.getName() + ",\n\n" +
////                    "Your account has been created.\n" +
////                    "Email: " + user.getEmail() + "\n" +
////                    "Password: " + user.getPassword() + "\n\n" +
////                    "Please login and change your password.");
////            mailSender.send(message);
////        } catch (Exception e) {
////            return "Doctor added, but failed to send email: " + e.getMessage();
////        }
//
//        auditService.logAction(doctor.getName(), user.getEmail(),"Doctor added");
//        return "Doctor added successfully with default password!";
//    }
//
//    @Override
//    public String updateUser(String authHeader, Long userId, User updatedUser) {
//        checkAdmin(authHeader);
//
//        User user = userRepo.findById(userId)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        user.setEmail(updatedUser.getEmail() != null ? updatedUser.getEmail() : user.getEmail());
//        user.setPassword(updatedUser.getPassword() != null ? updatedUser.getPassword() : user.getPassword());
//        user.setRole(updatedUser.getRole() != null ? updatedUser.getRole() : user.getRole());
//        user.setFirstLogin(updatedUser.isFirstLogin());
//
//        userRepo.save(user);
//        return "User updated successfully!";
//    }
//
//    @Override
//    public String updatePatient(String authHeader, Long patientId, Patient updatedPatient) {
//        checkAdmin(authHeader);
//
//        Patient patient = patientRepo.findById(patientId)
//                .orElseThrow(() -> new RuntimeException("Patient not found"));
//
//        patient.setName(updatedPatient.getName() != null ? updatedPatient.getName() : patient.getName());
//        patient.setDob(updatedPatient.getDob() != null ? updatedPatient.getDob() : patient.getDob());
//        patient.setGender(updatedPatient.getGender() != null ? updatedPatient.getGender() : patient.getGender());
//        patient.setPhone(updatedPatient.getPhone() != null ? updatedPatient.getPhone() : patient.getPhone());
//
//        if (updatedPatient.getUser() != null) {
//            patient.getUser().setEmail(updatedPatient.getUser().getEmail() != null ?
//                    updatedPatient.getUser().getEmail() : patient.getUser().getEmail());
//
//            if (updatedPatient.getUser().getPassword() != null &&
//                    !updatedPatient.getUser().getPassword().isBlank()) {
//                patient.getUser().setPassword(updatedPatient.getUser().getPassword());
//            }
//        }
//
//        patientRepo.save(patient);
//
////        SimpleMailMessage message = new SimpleMailMessage();
////        message.setTo(patient.getUser().getEmail());
////        message.setSubject("Your account has been updated");
////        message.setText("Hello " + patient.getName() + ",\n\nYour account details have been updated successfully.");
////        mailSender.send(message);
//        auditService.logAction(patient.getName(), patient.getUser().getEmail(),"Patient Updated");
//
//        return "Patient updated successfully!";
//    }
//
//    @Override
//    public String updateDoctor(String authHeader, Long doctorId, Doctor updatedDoctor) {
//        checkAdmin(authHeader);
//
//        Doctor doctor = doctorRepo.findById(doctorId)
//                .orElseThrow(() -> new RuntimeException("Doctor not found"));
//
//        doctor.setName(updatedDoctor.getName() != null ? updatedDoctor.getName() : doctor.getName());
//        doctor.setDob(updatedDoctor.getDob() != null ? updatedDoctor.getDob() : doctor.getDob());
//        doctor.setGender(updatedDoctor.getGender() != null ? updatedDoctor.getGender() : doctor.getGender());
//        doctor.setPhone(updatedDoctor.getPhone() != null ? updatedDoctor.getPhone() : doctor.getPhone());
//        doctor.setSpecialization(updatedDoctor.getSpecialization() != null ?
//                updatedDoctor.getSpecialization() : doctor.getSpecialization());
//
//        if (updatedDoctor.getUser() != null) {
//            doctor.getUser().setEmail(updatedDoctor.getUser().getEmail() != null ?
//                    updatedDoctor.getUser().getEmail() : doctor.getUser().getEmail());
//
//            if (updatedDoctor.getUser().getPassword() != null &&
//                    !updatedDoctor.getUser().getPassword().isBlank()) {
//                doctor.getUser().setPassword(updatedDoctor.getUser().getPassword());
//            }
//        }
//
//        doctorRepo.save(doctor);
//
////        SimpleMailMessage message = new SimpleMailMessage();
////        message.setTo(doctor.getUser().getEmail());
////        message.setSubject("Your account has been updated");
////        message.setText("Hello " + doctor.getName() + ",\n\nYour account details have been updated successfully.");
////        mailSender.send(message);
//
//        auditService.logAction(doctor.getName(), doctor.getUser().getEmail(),"Patient updated");
//
//        return "Doctor updated successfully!";
//    }
//
//    @Override
//    public List<Doctor> getAllDoctors(String authHeader) {
//        checkAdmin(authHeader);
//        return doctorRepo.findAll();
//    }
//
//    @Override
//    public List<Patient> getAllPatients(String authHeader) {
//        checkAdmin(authHeader);
//        return patientRepo.findAll();
//    }
//
//    @Override
//    public String deleteDoctor(String authHeader, Long doctorId) {
//        checkAdmin(authHeader);
//
//        Doctor doctor = doctorRepo.findById(doctorId)
//                .orElseThrow(() -> new RuntimeException("Doctor not found"));
//
//        userRepo.delete(doctor.getUser());
//        doctorRepo.delete(doctor);
//
//        return "Doctor deleted successfully!";
//    }
//
//    @Override
//    public String deletePatient(String authHeader, Long patientId) {
//        checkAdmin(authHeader);
//
//        Patient patient = patientRepo.findById(patientId)
//                .orElseThrow(() -> new RuntimeException("Patient not found"));
//
//        userRepo.delete(patient.getUser());
//        patientRepo.delete(patient);
//
//        return "Patient deleted successfully!";
//    }
//
//    @Override
//    public List<Patient> searchPatientsByName(String authHeader, String name) {
//        checkAdmin(authHeader);
//        return patientRepo.findByNameContainingIgnoreCase(name);
//    }
//
//    @Override
//    public List<Doctor> searchDoctorsByName(String authHeader, String name) {
//        checkAdmin(authHeader);
//        return doctorRepo.findByNameContainingIgnoreCase(name);
//    }
//
//    @Override
//    public ResponseEntity<List<PendingRegistration>> getAllPendingRegistrations(String authHeader) {
//        checkAdmin(authHeader);
//        List<PendingRegistration> pendingList = pendingRepo.findAll();
//        if (pendingList.isEmpty()) {
//            return ResponseEntity.noContent().build();
//        }
//        return ResponseEntity.ok(pendingList);
//    }
//
//
//    @Override
//    public ResponseEntity<String> approveRegistration(String authHeader, Long id) {
//        checkAdmin(authHeader);
//
//        PendingRegistration pending = pendingRepo.findById(id)
//                .orElseThrow(() -> new RuntimeException("Registration request not found"));
//
//        User user = new User();
//        user.setEmail(pending.getEmail());
//        user.setPassword(pending.getPassword());
//        Role mappedRole = Role.valueOf(pending.getRole().toUpperCase());
//        user.setRole(mappedRole);
//        user.setFirstLogin(true); // add this like in addPatient/addDoctor
//        userRepo.save(user);
//
//        if (pending.getRole().equalsIgnoreCase("PATIENT")) {
//            Patient patient = new Patient();
//            patient.setName(pending.getName());
//            patient.setDob(pending.getDob());
//            patient.setGender(pending.getGender());
//            patient.setPhone(pending.getPhone());
//            patient.setUser(user);
//            patientRepo.save(patient);
//        } else if (pending.getRole().equalsIgnoreCase("DOCTOR")) {
//            Doctor doctor = new Doctor();
//            doctor.setName(pending.getName());
//            doctor.setDob(pending.getDob());
//            doctor.setGender(pending.getGender());
//            doctor.setPhone(pending.getPhone());
//            doctor.setSpecialization(pending.getSpecialization());
//            doctor.setUser(user);
//            doctorRepo.save(doctor);
//        }
//
//        pendingRepo.delete(pending);
//
//        return ResponseEntity.ok("Registration approved and user added successfully!");
//    }
//
//    @Override
//    public String rejectRegistration(String authHeader, Long id) {
//        checkAdmin(authHeader);
//
//        Optional<PendingRegistration> pending = pendingRepo.findById(id);
//        if (pending.isEmpty()) {
//            return "Pending registration not found!";
//        }
//
//        pendingRepo.deleteById(id);
//        return "Registration request rejected!";
//    }
//
//    @Override
//    public ResponseEntity<List<LogData>> getLogData() {
//        return ResponseEntity.ok(logDataRepo.findAllByOrderByTimestampDesc());
//    }
//
//    @Override
//    public ResponseEntity<List<Doctor>> getPendingDoctors(String authHeader) {
//        checkAdmin(authHeader);
//        List<Doctor> pendingDoctors = doctorRepo.findByApprovalStatus(ApprovalStatus.PENDING);
//        if (pendingDoctors.isEmpty()) {
//            return ResponseEntity.noContent().build();
//        }
//        return ResponseEntity.ok(pendingDoctors);
//    }
//
//    @Override
//    public ResponseEntity<String> approveDoctor(String authHeader, Long id, String messageText) {
//        checkAdmin(authHeader);
//
//        Doctor doctor = doctorRepo.findById(id)
//                .orElseThrow(() -> new RuntimeException("Doctor not found"));
//
//        doctor.setApprovalStatus(ApprovalStatus.APPROVED);
//        doctor.setAdminMessage("APPROVED: " + messageText);
//        doctorRepo.save(doctor);
//
//        return ResponseEntity.ok("Doctor approved successfully with message saved.");
//    }
//
//    @Override
//    public ResponseEntity<String> rejectDoctor(String authHeader, Long id, String messageText) {
//        checkAdmin(authHeader);
//
//        Doctor doctor = doctorRepo.findById(id)
//                .orElseThrow(() -> new RuntimeException("Doctor not found"));
//
//        doctor.setApprovalStatus(ApprovalStatus.REJECTED);
//        doctor.setAdminMessage("REJECTED: " + messageText);
//        doctorRepo.save(doctor);
//
//        return ResponseEntity.ok("Doctor rejected successfully with message: " + messageText);
//    }
//
//    public ResponseEntity<Resource> viewDoctorDocument(String authHeader, Long doctorId, String type) throws MalformedURLException {
//        Doctor doctor = doctorRepo.findById(doctorId).orElse(null);
//        if (doctor == null) {
//            return ResponseEntity.notFound().build();
//        }
//
//        String filePath = null;
//        if ("doctor_certificate".equals(type)) {
//            filePath = doctor.getDoctorCertificateLink();
//        } else if ("government_id".equals(type)) {
//            filePath = doctor.getGovernmentIdProofLink();
//        }
//
//        if (filePath == null || filePath.isEmpty()) {
//            return ResponseEntity.notFound().build();
//        }
//
//        File file = new File(filePath);
//        if (!file.exists()) {
//            return ResponseEntity.notFound().build();
//        }
//
//        Resource resource = new UrlResource(file.toURI());
//        return ResponseEntity.ok()
//                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getName() + "\"")
//                .contentType(MediaType.APPLICATION_PDF)
//                .body(resource);
//    }
//
//
//}
