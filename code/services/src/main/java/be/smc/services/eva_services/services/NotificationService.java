package be.smc.services.eva_services.services;

/**
 * Service pour les notifications
 */
public interface NotificationService {
    void sendServiceRequestNotification(Long serviceRequestId);
    void sendProposalNotification(Long proposalId);
    void sendProposalAcceptedNotification(Long proposalId);
    void sendProposalRejectedNotification(Long proposalId);
    void sendAppointmentReminderNotification(Long serviceRequestId, int hoursBeforeAppointment);
    void sendReviewRequestNotification(Long serviceRequestId);
    void sendProviderVerificationNotification(Long providerId);
}