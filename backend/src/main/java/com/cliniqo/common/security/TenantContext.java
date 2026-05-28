package com.cliniqo.common.security;

import java.util.UUID;

public final class TenantContext {
    private static final ThreadLocal<UUID> CURRENT_CLINIC = new ThreadLocal<>();

    private TenantContext() {}

    public static void setClinicId(UUID clinicId) {
        CURRENT_CLINIC.set(clinicId);
    }

    public static UUID getClinicId() {
        return CURRENT_CLINIC.get();
    }

    public static void clear() {
        CURRENT_CLINIC.remove();
    }
}
