package com.cliniqo.appointment.service;

import com.cliniqo.appointment.dto.AppointmentDtos.*;
import com.cliniqo.appointment.entity.Appointment;
import com.cliniqo.appointment.enums.AppointmentStatus;
import com.cliniqo.appointment.repository.AppointmentRepository;
import com.cliniqo.common.dto.PaginatedResponse;
import com.cliniqo.common.exception.ConflictException;
import com.cliniqo.common.exception.ResourceNotFoundException;
import com.cliniqo.common.security.CurrentUser;
import com.cliniqo.doctor.repository.DoctorRepository;
import com.cliniqo.patient.repository.PatientRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AppointmentServiceImpl implements AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    public AppointmentServiceImpl(AppointmentRepository appointmentRepository, DoctorRepository doctorRepository, PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository; this.doctorRepository = doctorRepository; this.patientRepository = patientRepository;
    }
    @Override public AppointmentResponse create(AppointmentRequest request) {
        UUID clinicId = clinicId();
        doctorRepository.findByIdAndClinicId(request.doctorId(), clinicId).orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", request.doctorId()));
        patientRepository.findByIdAndClinicId(request.patientId(), clinicId).orElseThrow(() -> new ResourceNotFoundException("Patient", "id", request.patientId()));
        if (appointmentRepository.existsByClinicIdAndDoctorIdAndAppointmentDateAndStartTimeAndStatus(clinicId, request.doctorId(), request.appointmentDate(), request.startTime(), AppointmentStatus.SCHEDULED)) {
            throw new ConflictException("Appointment slot is already booked");
        }
        Appointment a = new Appointment(); a.setClinicId(clinicId); a.setDoctorId(request.doctorId()); a.setPatientId(request.patientId());
        a.setAppointmentDate(request.appointmentDate()); a.setStartTime(request.startTime()); a.setEndTime(request.startTime().plusMinutes(30)); a.setReason(request.reason());
        return toResponse(appointmentRepository.save(a));
    }
    @Override @Transactional(readOnly = true) public PaginatedResponse<AppointmentResponse> list(Pageable pageable) { return PaginatedResponse.from(appointmentRepository.findByClinicId(clinicId(), pageable).map(this::toResponse)); }
    @Override @Transactional(readOnly = true) public List<AppointmentResponse> today() { return appointmentRepository.findByClinicIdAndAppointmentDate(clinicId(), LocalDate.now()).stream().map(this::toResponse).toList(); }
    @Override @Transactional(readOnly = true) public AppointmentResponse get(UUID id) { return toResponse(find(id)); }
    @Override public AppointmentResponse reschedule(UUID id, RescheduleRequest request) {
        Appointment a = find(id);
        if (appointmentRepository.existsByClinicIdAndDoctorIdAndAppointmentDateAndStartTimeAndStatus(a.getClinicId(), a.getDoctorId(), request.appointmentDate(), request.startTime(), AppointmentStatus.SCHEDULED)) throw new ConflictException("Appointment slot is already booked");
        a.setAppointmentDate(request.appointmentDate()); a.setStartTime(request.startTime()); a.setEndTime(request.startTime().plusMinutes(30)); a.setStatus(AppointmentStatus.SCHEDULED);
        return toResponse(a);
    }
    @Override public AppointmentResponse cancel(UUID id, CancelRequest request) { Appointment a = find(id); a.setStatus(AppointmentStatus.CANCELLED); a.setCancellationReason(request.reason()); return toResponse(a); }
    @Override public AppointmentResponse updateStatus(UUID id, StatusRequest request) { Appointment a = find(id); a.setStatus(request.status()); return toResponse(a); }
    @Override @Transactional(readOnly = true) public List<AppointmentResponse> byPatient(UUID patientId) {
        patientRepository.findByIdAndClinicId(patientId, clinicId()).orElseThrow(() -> new ResourceNotFoundException("Patient", "id", patientId));
        return appointmentRepository.findByClinicId(clinicId(), Pageable.unpaged()).stream().filter(a -> a.getPatientId().equals(patientId)).map(this::toResponse).toList();
    }
    private Appointment find(UUID id) { return appointmentRepository.findByIdAndClinicId(id, clinicId()).orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", id)); }
    private UUID clinicId() { return CurrentUser.require().getClinicId(); }
    private AppointmentResponse toResponse(Appointment a) { return new AppointmentResponse(a.getId(), a.getClinicId(), a.getDoctorId(), a.getPatientId(), a.getAppointmentDate(), a.getStartTime(), a.getEndTime(), a.getStatus(), a.getReason(), a.getCancellationReason()); }
}
