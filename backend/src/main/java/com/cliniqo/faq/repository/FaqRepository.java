package com.cliniqo.faq.repository;

import com.cliniqo.faq.entity.Faq;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FaqRepository extends JpaRepository<Faq, UUID> {
    Page<Faq> findByClinicId(UUID clinicId, Pageable pageable);
    Optional<Faq> findByIdAndClinicId(UUID id, UUID clinicId);
}
