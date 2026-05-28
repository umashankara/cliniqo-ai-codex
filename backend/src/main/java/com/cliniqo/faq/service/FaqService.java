package com.cliniqo.faq.service;

import com.cliniqo.common.dto.PaginatedResponse;
import com.cliniqo.faq.dto.FaqDtos.FaqRequest;
import com.cliniqo.faq.dto.FaqDtos.FaqResponse;
import java.util.UUID;
import org.springframework.data.domain.Pageable;

public interface FaqService {
    FaqResponse create(FaqRequest request);
    PaginatedResponse<FaqResponse> list(Pageable pageable);
    FaqResponse update(UUID id, FaqRequest request);
    void delete(UUID id);
}
