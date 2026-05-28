package com.cliniqo.clinic.service;

import com.cliniqo.clinic.dto.ClinicDtos.ClinicRequest;
import com.cliniqo.clinic.dto.ClinicDtos.ClinicResponse;
import com.cliniqo.clinic.dto.ClinicDtos.ClinicSettingsRequest;
import com.cliniqo.clinic.entity.Clinic;
import com.cliniqo.clinic.repository.ClinicRepository;
import com.cliniqo.common.dto.PaginatedResponse;
import com.cliniqo.common.exception.ConflictException;
import com.cliniqo.common.exception.ResourceNotFoundException;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ClinicServiceImpl implements ClinicService {
    private final ClinicRepository clinicRepository;

    public ClinicServiceImpl(ClinicRepository clinicRepository) {
        this.clinicRepository = clinicRepository;
    }

    @Override
    public ClinicResponse create(ClinicRequest request) {
        if (clinicRepository.existsBySlug(request.slug())) throw new ConflictException("Clinic slug already exists");
        Clinic clinic = new Clinic();
        apply(clinic, request);
        return toResponse(clinicRepository.save(clinic));
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<ClinicResponse> list(Pageable pageable) {
        return PaginatedResponse.from(clinicRepository.findAll(pageable).map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public ClinicResponse get(UUID id) {
        return toResponse(find(id));
    }

    @Override
    public ClinicResponse update(UUID id, ClinicRequest request) {
        Clinic clinic = find(id);
        apply(clinic, request);
        return toResponse(clinic);
    }

    @Override
    public ClinicResponse updateSettings(UUID id, ClinicSettingsRequest request) {
        Clinic clinic = find(id);
        clinic.setDefaultLanguage(request.defaultLanguage());
        clinic.setSlotDurationMinutes(request.slotDurationMinutes());
        clinic.setMaxAdvanceBookingDays(request.maxAdvanceBookingDays());
        clinic.setMinBookingNoticeHours(request.minBookingNoticeHours());
        clinic.setCancellationCutoffHours(request.cancellationCutoffHours());
        return toResponse(clinic);
    }

    @Override
    public ClinicResponse updateStatus(UUID id, boolean active) {
        Clinic clinic = find(id);
        clinic.setActive(active);
        return toResponse(clinic);
    }

    private Clinic find(UUID id) {
        return clinicRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Clinic", "id", id));
    }

    private void apply(Clinic clinic, ClinicRequest request) {
        clinic.setName(request.name());
        clinic.setSlug(request.slug());
        clinic.setPhone(request.phone());
        clinic.setEmail(request.email());
        clinic.setAddress(request.address());
        clinic.setCity(request.city());
        clinic.setState(request.state());
        clinic.setPincode(request.pincode());
        clinic.setWhatsappBusinessNumber(request.whatsappBusinessNumber());
    }

    private ClinicResponse toResponse(Clinic c) {
        return new ClinicResponse(c.getId(), c.getName(), c.getSlug(), c.getPhone(), c.getEmail(), c.getAddress(),
                c.getCity(), c.getState(), c.getPincode(), c.getWhatsappBusinessNumber(), c.getDefaultLanguage(),
                c.getSlotDurationMinutes(), c.getMaxAdvanceBookingDays(), c.getMinBookingNoticeHours(),
                c.getCancellationCutoffHours(), c.getActive());
    }
}
