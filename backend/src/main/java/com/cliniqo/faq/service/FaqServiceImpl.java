package com.cliniqo.faq.service;

import com.cliniqo.common.dto.PaginatedResponse;
import com.cliniqo.common.exception.ResourceNotFoundException;
import com.cliniqo.common.security.CurrentUser;
import com.cliniqo.faq.dto.FaqDtos.FaqRequest;
import com.cliniqo.faq.dto.FaqDtos.FaqResponse;
import com.cliniqo.faq.entity.Faq;
import com.cliniqo.faq.repository.FaqRepository;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FaqServiceImpl implements FaqService {
    private final FaqRepository faqRepository;
    public FaqServiceImpl(FaqRepository faqRepository) { this.faqRepository = faqRepository; }
    @Override public FaqResponse create(FaqRequest request) { Faq f = new Faq(); f.setClinicId(clinicId()); apply(f, request); return toResponse(faqRepository.save(f)); }
    @Override @Transactional(readOnly = true) public PaginatedResponse<FaqResponse> list(Pageable pageable) { return PaginatedResponse.from(faqRepository.findByClinicId(clinicId(), pageable).map(this::toResponse)); }
    @Override public FaqResponse update(UUID id, FaqRequest request) { Faq f = find(id); apply(f, request); return toResponse(f); }
    @Override public void delete(UUID id) { faqRepository.delete(find(id)); }
    private Faq find(UUID id) { return faqRepository.findByIdAndClinicId(id, clinicId()).orElseThrow(() -> new ResourceNotFoundException("FAQ", "id", id)); }
    private UUID clinicId() { return CurrentUser.require().getClinicId(); }
    private void apply(Faq f, FaqRequest r) { f.setCategory(r.category()); f.setQuestion(r.question()); f.setAnswer(r.answer()); if (r.active() != null) f.setActive(r.active()); }
    private FaqResponse toResponse(Faq f) { return new FaqResponse(f.getId(), f.getClinicId(), f.getCategory(), f.getQuestion(), f.getAnswer(), f.getActive()); }
}
