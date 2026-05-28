package com.cliniqo.faq.controller;

import com.cliniqo.common.dto.ApiResponse;
import com.cliniqo.common.dto.PaginatedResponse;
import com.cliniqo.faq.dto.FaqDtos.FaqRequest;
import com.cliniqo.faq.dto.FaqDtos.FaqResponse;
import com.cliniqo.faq.service.FaqService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/faqs")
@PreAuthorize("hasRole('CLINIC_ADMIN')")
public class FaqController {
    private final FaqService faqService;
    public FaqController(FaqService faqService) { this.faqService = faqService; }
    @Operation(summary = "List FAQs") @GetMapping public ApiResponse<PaginatedResponse<FaqResponse>> list(Pageable pageable) { return ApiResponse.success(faqService.list(pageable)); }
    @Operation(summary = "Create FAQ") @PostMapping public ApiResponse<FaqResponse> create(@Valid @RequestBody FaqRequest request) { return ApiResponse.success(faqService.create(request), "FAQ created"); }
    @Operation(summary = "Update FAQ") @PutMapping("/{id}") public ApiResponse<FaqResponse> update(@PathVariable UUID id, @Valid @RequestBody FaqRequest request) { return ApiResponse.success(faqService.update(id, request), "FAQ updated"); }
    @Operation(summary = "Delete FAQ") @DeleteMapping("/{id}") public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) { faqService.delete(id); return ResponseEntity.ok(ApiResponse.success(null, "FAQ deleted")); }
}
