package com.cliniqo.patient.repository;

import com.cliniqo.patient.entity.Patient;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, UUID> {
    Page<Patient> findByClinicIdAndNameContainingIgnoreCase(UUID clinicId, String name, Pageable pageable);
    Page<Patient> findByClinicId(UUID clinicId, Pageable pageable);
    Optional<Patient> findByIdAndClinicId(UUID id, UUID clinicId);
    Optional<Patient> findByClinicIdAndPhone(UUID clinicId, String phone);
}
