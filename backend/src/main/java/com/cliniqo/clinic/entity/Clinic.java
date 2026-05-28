package com.cliniqo.clinic.entity;

import com.cliniqo.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "clinics")
public class Clinic extends BaseEntity {
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, unique = true)
    private String slug;
    private String phone;
    private String email;
    @Column(columnDefinition = "text")
    private String address;
    private String city;
    private String state;
    private String pincode;
    @Column(name = "whatsapp_business_number")
    private String whatsappBusinessNumber;
    @Column(name = "default_language", nullable = false)
    private String defaultLanguage = "en";
    @Column(name = "slot_duration_minutes", nullable = false)
    private Integer slotDurationMinutes = 30;
    @Column(name = "max_advance_booking_days", nullable = false)
    private Integer maxAdvanceBookingDays = 30;
    @Column(name = "min_booking_notice_hours", nullable = false)
    private Integer minBookingNoticeHours = 1;
    @Column(name = "cancellation_cutoff_hours", nullable = false)
    private Integer cancellationCutoffHours = 2;
    @Column(nullable = false)
    private Boolean active = true;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public String getWhatsappBusinessNumber() { return whatsappBusinessNumber; }
    public void setWhatsappBusinessNumber(String whatsappBusinessNumber) { this.whatsappBusinessNumber = whatsappBusinessNumber; }
    public String getDefaultLanguage() { return defaultLanguage; }
    public void setDefaultLanguage(String defaultLanguage) { this.defaultLanguage = defaultLanguage; }
    public Integer getSlotDurationMinutes() { return slotDurationMinutes; }
    public void setSlotDurationMinutes(Integer slotDurationMinutes) { this.slotDurationMinutes = slotDurationMinutes; }
    public Integer getMaxAdvanceBookingDays() { return maxAdvanceBookingDays; }
    public void setMaxAdvanceBookingDays(Integer maxAdvanceBookingDays) { this.maxAdvanceBookingDays = maxAdvanceBookingDays; }
    public Integer getMinBookingNoticeHours() { return minBookingNoticeHours; }
    public void setMinBookingNoticeHours(Integer minBookingNoticeHours) { this.minBookingNoticeHours = minBookingNoticeHours; }
    public Integer getCancellationCutoffHours() { return cancellationCutoffHours; }
    public void setCancellationCutoffHours(Integer cancellationCutoffHours) { this.cancellationCutoffHours = cancellationCutoffHours; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
