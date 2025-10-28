package com.healthcare.medVault.dao;

import com.healthcare.medVault.model.MedicalRecord;
import com.healthcare.medVault.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicalRecordRepo extends JpaRepository<MedicalRecord, Long> {

    List<MedicalRecord> findByPatientId(Long id);
}