package com.cliniqo.doctor.repository;

import com.cliniqo.doctor.entity.Doctor;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor, UUID> {
    Page<Doctor> findByClinicId(UUID clinicId, Pageable pageable);
    Optional<Doctor> findByIdAndClinicId(UUID id, UUID clinicId);
}
