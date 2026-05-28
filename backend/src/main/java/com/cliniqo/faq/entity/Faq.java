package com.cliniqo.faq.entity;

import com.cliniqo.common.entity.BaseEntity;
import com.cliniqo.faq.enums.FaqCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "faqs")
public class Faq extends BaseEntity {
    @Column(name = "clinic_id", nullable = false)
    private UUID clinicId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FaqCategory category;
    @Column(nullable = false, columnDefinition = "text")
    private String question;
    @Column(nullable = false, columnDefinition = "text")
    private String answer;
    @Column(nullable = false)
    private Boolean active = true;

    public UUID getClinicId() { return clinicId; }
    public void setClinicId(UUID clinicId) { this.clinicId = clinicId; }
    public FaqCategory getCategory() { return category; }
    public void setCategory(FaqCategory category) { this.category = category; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
