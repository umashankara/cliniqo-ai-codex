package com.cliniqo.doctor.service;

import com.cliniqo.appointment.enums.AppointmentStatus;
import com.cliniqo.appointment.repository.AppointmentRepository;
import com.cliniqo.common.dto.PaginatedResponse;
import com.cliniqo.common.exception.ResourceNotFoundException;
import com.cliniqo.common.security.CurrentUser;
import com.cliniqo.doctor.dto.DoctorDtos.*;
import com.cliniqo.doctor.entity.Doctor;
import com.cliniqo.doctor.entity.DoctorSchedule;
import com.cliniqo.doctor.enums.DayOfWeek;
import com.cliniqo.doctor.repository.DoctorRepository;
import com.cliniqo.doctor.repository.DoctorScheduleRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DoctorServiceImpl implements DoctorService {
    private final DoctorRepository doctorRepository;
    private final DoctorScheduleRepository scheduleRepository;
    private final AppointmentRepository appointmentRepository;
    public DoctorServiceImpl(DoctorRepository doctorRepository, DoctorScheduleRepository scheduleRepository, AppointmentRepository appointmentRepository) {
        this.doctorRepository = doctorRepository; this.scheduleRepository = scheduleRepository; this.appointmentRepository = appointmentRepository;
    }
    @Override public DoctorResponse create(DoctorRequest request) { Doctor d = new Doctor(); d.setClinicId(clinicId()); apply(d, request); return toResponse(doctorRepository.save(d)); }
    @Override @Transactional(readOnly = true) public PaginatedResponse<DoctorResponse> list(Pageable pageable) { return PaginatedResponse.from(doctorRepository.findByClinicId(clinicId(), pageable).map(this::toResponse)); }
    @Override @Transactional(readOnly = true) public DoctorResponse get(UUID id) { return toResponse(find(id)); }
    @Override public DoctorResponse update(UUID id, DoctorRequest request) { Doctor d = find(id); apply(d, request); return toResponse(d); }
    @Override public DoctorResponse updateStatus(UUID id, boolean active) { Doctor d = find(id); d.setActive(active); return toResponse(d); }
    @Override public List<ScheduleResponse> updateSchedules(UUID doctorId, List<ScheduleRequest> requests) {
        find(doctorId); UUID clinicId = clinicId(); scheduleRepository.deleteByClinicIdAndDoctorId(clinicId, doctorId);
        return requests.stream().map(r -> {
            DoctorSchedule s = new DoctorSchedule(); s.setClinicId(clinicId); s.setDoctorId(doctorId); s.setDayOfWeek(r.dayOfWeek());
            s.setStartTime(r.startTime()); s.setEndTime(r.endTime()); s.setActive(r.active() == null || r.active());
            return toScheduleResponse(scheduleRepository.save(s));
        }).toList();
    }
    @Override @Transactional(readOnly = true) public List<ScheduleResponse> schedules(UUID doctorId) { find(doctorId); return scheduleRepository.findByClinicIdAndDoctorId(clinicId(), doctorId).stream().map(this::toScheduleResponse).toList(); }
    @Override @Transactional(readOnly = true) public AvailabilityResponse availability(UUID doctorId, LocalDate date) {
        find(doctorId); UUID clinicId = clinicId(); DayOfWeek dow = DayOfWeek.valueOf(date.getDayOfWeek().name());
        List<LocalTime> slots = scheduleRepository.findByClinicIdAndDoctorIdAndDayOfWeekAndActiveTrue(clinicId, doctorId, dow).stream()
                .flatMap(schedule -> slots(schedule.getStartTime(), schedule.getEndTime()).stream())
                .filter(slot -> !appointmentRepository.existsByClinicIdAndDoctorIdAndAppointmentDateAndStartTimeAndStatus(clinicId, doctorId, date, slot, AppointmentStatus.SCHEDULED))
                .toList();
        return new AvailabilityResponse(doctorId, date, slots);
    }
    private List<LocalTime> slots(LocalTime start, LocalTime end) {
        java.util.ArrayList<LocalTime> result = new java.util.ArrayList<>();
        for (LocalTime cursor = start; cursor.plusMinutes(30).compareTo(end) <= 0; cursor = cursor.plusMinutes(30)) result.add(cursor);
        return result;
    }
    private Doctor find(UUID id) { return doctorRepository.findByIdAndClinicId(id, clinicId()).orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", id)); }
    private UUID clinicId() { return CurrentUser.require().getClinicId(); }
    private void apply(Doctor d, DoctorRequest r) { d.setName(r.name()); d.setSpecialization(r.specialization()); d.setPhone(r.phone()); d.setEmail(r.email()); d.setConsultationFee(r.consultationFee()); }
    private DoctorResponse toResponse(Doctor d) { return new DoctorResponse(d.getId(), d.getClinicId(), d.getName(), d.getSpecialization(), d.getPhone(), d.getEmail(), d.getConsultationFee(), d.getActive()); }
    private ScheduleResponse toScheduleResponse(DoctorSchedule s) { return new ScheduleResponse(s.getId(), s.getDayOfWeek(), s.getStartTime(), s.getEndTime(), s.getActive()); }
}
