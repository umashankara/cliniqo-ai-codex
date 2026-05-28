package com.cliniqo.patient.service;

import com.cliniqo.common.dto.PaginatedResponse;
import com.cliniqo.common.exception.ResourceNotFoundException;
import com.cliniqo.common.security.CurrentUser;
import com.cliniqo.patient.dto.PatientDtos.PatientRequest;
import com.cliniqo.patient.dto.PatientDtos.PatientResponse;
import com.cliniqo.patient.entity.Patient;
import com.cliniqo.patient.repository.PatientRepository;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PatientServiceImpl implements PatientService {
    private final PatientRepository patientRepository;
    public PatientServiceImpl(PatientRepository patientRepository) { this.patientRepository = patientRepository; }

    @Override public PatientResponse create(PatientRequest request) {
        Patient patient = new Patient();
        patient.setClinicId(clinicId());
        apply(patient, request);
        return toResponse(patientRepository.save(patient));
    }
    @Override @Transactional(readOnly = true)
    public PaginatedResponse<PatientResponse> list(String search, Pageable pageable) {
        UUID clinicId = clinicId();
        var page = (search == null || search.isBlank())
                ? patientRepository.findByClinicId(clinicId, pageable)
                : patientRepository.findByClinicIdAndNameContainingIgnoreCase(clinicId, search, pageable);
        return PaginatedResponse.from(page.map(this::toResponse));
    }
    @Override @Transactional(readOnly = true) public PatientResponse get(UUID id) { return toResponse(find(id)); }
    @Override public PatientResponse update(UUID id, PatientRequest request) { Patient p = find(id); apply(p, request); return toResponse(p); }

    private Patient find(UUID id) { return patientRepository.findByIdAndClinicId(id, clinicId()).orElseThrow(() -> new ResourceNotFoundException("Patient", "id", id)); }
    private UUID clinicId() { return CurrentUser.require().getClinicId(); }
    private void apply(Patient p, PatientRequest r) {
        p.setName(r.name()); p.setPhone(r.phone()); p.setEmail(r.email()); p.setDateOfBirth(r.dateOfBirth());
        p.setGender(r.gender()); if (r.preferredLanguage() != null) p.setPreferredLanguage(r.preferredLanguage());
    }
    private PatientResponse toResponse(Patient p) { return new PatientResponse(p.getId(), p.getClinicId(), p.getName(), p.getPhone(), p.getEmail(), p.getDateOfBirth(), p.getGender(), p.getPreferredLanguage()); }
}
