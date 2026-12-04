package com.vitalcare.dto;

public class HealthSummaryDto {

    private long totalPrescriptions;
    private long activeReminders;
    private long consultationsThisYear;
    private long medicinesOrdered;
    private int healthScore;

    public HealthSummaryDto(long totalPrescriptions, long activeReminders,
                            long consultationsThisYear, long medicinesOrdered, int healthScore) {
        this.totalPrescriptions = totalPrescriptions;
        this.activeReminders = activeReminders;
        this.consultationsThisYear = consultationsThisYear;
        this.medicinesOrdered = medicinesOrdered;
        this.healthScore = healthScore;
    }

    public long getTotalPrescriptions() { return totalPrescriptions; }
    public long getActiveReminders() { return activeReminders; }
    public long getConsultationsThisYear() { return consultationsThisYear; }
    public long getMedicinesOrdered() { return medicinesOrdered; }
    public int getHealthScore() { return healthScore; }
}
