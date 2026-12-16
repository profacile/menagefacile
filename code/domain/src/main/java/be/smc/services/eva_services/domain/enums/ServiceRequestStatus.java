package be.smc.services.eva_services.domain.enums;

public enum ServiceRequestStatus {
        PENDING, // Initial state when created
        OPEN,    // Published and accepting proposals
        ASSIGNED, // Provider selected but not yet scheduled
        SCHEDULED, // Date and time agreed upon
        COMPLETED, // Service was performed
    IN_PROGRESS, CLOSED, CANCELLED  // Cancelled by client or system
    }