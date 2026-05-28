package com.cliniqo.appointment.repository;

import com.cliniqo.appointment.entity.Appointment;
import com.cliniqo.appointment.enums.AppointmentStatus;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    Page<Appointment> findByClinicId(UUID clinicId, Pageable pageable);
    List<Appointment> findByClinicIdAndAppointmentDate(UUID clinicId, LocalDate date);
    Optional<Appointment> findByIdAndClinicId(UUID id, UUID clinicId);
    boolean existsByClinicIdAndDoctorIdAndAppointmentDateAndStartTimeAndStatus(
            UUID clinicId, UUID doctorId, LocalDate date, LocalTime startTime, AppointmentStatus status);
    long countByClinicIdAndAppointmentDateAndStatus(UUID clinicId, LocalDate date, AppointmentStatus status);
    long countByClinicIdAndStatus(UUID clinicId, AppointmentStatus status);
}
