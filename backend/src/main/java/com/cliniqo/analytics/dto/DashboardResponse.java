package com.cliniqo.analytics.dto;

public record DashboardResponse(long todayScheduled, long totalScheduled, long completed, long cancelled, long noShows) {}
