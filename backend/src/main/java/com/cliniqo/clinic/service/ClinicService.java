package com.cliniqo.clinic.service;

import com.cliniqo.clinic.dto.ClinicDtos.ClinicRequest;
import com.cliniqo.clinic.dto.ClinicDtos.ClinicResponse;
import com.cliniqo.clinic.dto.ClinicDtos.ClinicSettingsRequest;
import com.cliniqo.common.dto.PaginatedResponse;
import java.util.UUID;
import org.springframework.data.domain.Pageable;

public interface ClinicService {
    ClinicResponse create(ClinicRequest request);
    PaginatedResponse<ClinicResponse> list(Pageable pageable);
    ClinicResponse get(UUID id);
    ClinicResponse update(UUID id, ClinicRequest request);
    ClinicResponse updateSettings(UUID id, ClinicSettingsRequest request);
    ClinicResponse updateStatus(UUID id, boolean active);
}
