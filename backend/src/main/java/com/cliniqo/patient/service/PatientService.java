package com.cliniqo.patient.service;

import com.cliniqo.common.dto.PaginatedResponse;
import com.cliniqo.patient.dto.PatientDtos.PatientRequest;
import com.cliniqo.patient.dto.PatientDtos.PatientResponse;
import java.util.UUID;
import org.springframework.data.domain.Pageable;

public interface PatientService {
    PatientResponse create(PatientRequest request);
    PaginatedResponse<PatientResponse> list(String search, Pageable pageable);
    PatientResponse get(UUID id);
    PatientResponse update(UUID id, PatientRequest request);
}
