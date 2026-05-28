package com.cliniqo.doctor.repository;

import com.cliniqo.doctor.entity.DoctorSchedule;
import com.cliniqo.doctor.enums.DayOfWeek;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, UUID> {
    List<DoctorSchedule> findByClinicIdAndDoctorId(UUID clinicId, UUID doctorId);
    List<DoctorSchedule> findByClinicIdAndDoctorIdAndDayOfWeekAndActiveTrue(UUID clinicId, UUID doctorId, DayOfWeek dayOfWeek);
    void deleteByClinicIdAndDoctorId(UUID clinicId, UUID doctorId);
}
