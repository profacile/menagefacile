package be.smc.services.eva_services.services.impl;

import be.smc.services.eva_services.domain.enums.ServiceRequestStatus;
import be.smc.services.eva_services.domain.models.*;
import be.smc.services.eva_services.domain.repositories.EvaProviderRepository;
import be.smc.services.eva_services.domain.repositories.RequestProposalRepository;
import be.smc.services.eva_services.domain.repositories.ServiceRequestRepository;
import be.smc.services.eva_services.services.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final ServiceRequestRepository serviceRequestRepository;
    private final RequestProposalRepository proposalRepository;
    private final EvaProviderRepository providerRepository;
    private final JavaMailSender mailSender;
    
    // Pourrait être configuré depuis les propriétés de l'application
    private final String appBaseUrl = "https://evaservices.com";
    private final String supportEmail = "support@evaservices.com";

    @Override
    @Async
    @Transactional(readOnly = true)
    public void sendServiceRequestNotification(Long serviceRequestId) {
        log.info("Sending service request notification for request ID: {}", serviceRequestId);
        
        ServiceRequest serviceRequest = serviceRequestRepository.findById(serviceRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Service request not found with ID: " + serviceRequestId));
        
        // Trouver les prestataires qui correspondent au type de service
        List<EvaProvider> matchingProviders = providerRepository.findByServiceType(serviceRequest.getServiceType());
        
        for (EvaProvider provider : matchingProviders) {
            // Envoyer un email à chaque prestataire
            sendEmail(
                provider.getEvaUser().getEmail(),
                "Nouvelle demande de service disponible",
                String.format(
                    "Bonjour %s,\n\n" +
                    "Une nouvelle demande de service correspondant à vos compétences est disponible:\n" +
                    "Titre: %s\n" +
                    "Type de service: %s\n" +
                    "Lieu: %s\n\n" +
                    "Pour voir les détails et proposer vos services, cliquez sur ce lien:\n" +
                    "%s/provider/service-requests/%d\n\n" +
                    "Cordialement,\n" +
                    "L'équipe Eva Services",
                    provider.getEvaUser().getFirstName(),
                    serviceRequest.getTitle(),
                    serviceRequest.getServiceType(),
                    serviceRequest.getLocation(),
                    appBaseUrl,
                    serviceRequestId
                )
            );
        }
    }

    @Override
    @Async
    @Transactional(readOnly = true)
    public void sendProposalNotification(Long proposalId) {
        log.info("Sending proposal notification for proposal ID: {}", proposalId);
        
        RequestProposal proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found with ID: " + proposalId));
        
        ServiceRequest serviceRequest = proposal.getServiceRequest();
        EvaClient client = serviceRequest.getClient();
        EvaProvider provider = proposal.getProvider();
        
        // Envoyer un email au client
        sendEmail(
            client.getEvaUser().getEmail(),
            "Nouvelle proposition pour votre demande de service",
            String.format(
                "Bonjour %s,\n\n" +
                "Vous avez reçu une nouvelle proposition pour votre demande de service :\n" +
                "Titre de la demande: %s\n" +
                "Prestataire: %s %s\n" +
                "Prix proposé: %.2f €\n\n" +
                "Pour voir les détails et répondre à cette proposition, cliquez sur ce lien:\n" +
                "%s/client/service-requests/%d/proposals\n\n" +
                "Cordialement,\n" +
                "L'équipe Eva Services",
                client.getEvaUser().getFirstName(),
                serviceRequest.getTitle(),
                provider.getEvaUser().getFirstName(),
                provider.getEvaUser().getLastName(),
                proposal.getPrice(),
                appBaseUrl,
                serviceRequest.getId()
            )
        );
    }

    @Override
    @Async
    @Transactional(readOnly = true)
    public void sendProposalAcceptedNotification(Long proposalId) {
        log.info("Sending proposal accepted notification for proposal ID: {}", proposalId);
        
        RequestProposal proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found with ID: " + proposalId));
        
        ServiceRequest serviceRequest = proposal.getServiceRequest();
        EvaProvider provider = proposal.getProvider();
        
        // Envoyer un email au prestataire
        sendEmail(
            provider.getEvaUser().getEmail(),
            "Votre proposition a été acceptée",
            String.format(
                "Félicitations %s,\n\n" +
                "Votre proposition pour la demande de service suivante a été acceptée :\n" +
                "Titre de la demande: %s\n" +
                "Client: %s %s\n" +
                "Prix accepté: %.2f €\n\n" +
                "La prochaine étape consiste à définir vos disponibilités pour planifier le service.\n" +
                "Pour cela, cliquez sur ce lien:\n" +
                "%s/provider/service-requests/%d/schedule\n\n" +
                "Cordialement,\n" +
                "L'équipe Eva Services",
                provider.getEvaUser().getFirstName(),
                serviceRequest.getTitle(),
                serviceRequest.getClient().getEvaUser().getFirstName(),
                serviceRequest.getClient().getEvaUser().getLastName(),
                proposal.getPrice(),
                appBaseUrl,
                serviceRequest.getId()
            )
        );
    }

    @Override
    @Async
    @Transactional(readOnly = true)
    public void sendProposalRejectedNotification(Long proposalId) {
        log.info("Sending proposal rejected notification for proposal ID: {}", proposalId);
        
        RequestProposal proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found with ID: " + proposalId));
        
        ServiceRequest serviceRequest = proposal.getServiceRequest();
        EvaProvider provider = proposal.getProvider();
        
        // Envoyer un email au prestataire
        sendEmail(
            provider.getEvaUser().getEmail(),
            "Votre proposition n'a pas été retenue",
            String.format(
                "Bonjour %s,\n\n" +
                "Nous sommes désolés de vous informer que votre proposition pour la demande de service suivante n'a pas été retenue :\n" +
                "Titre de la demande: %s\n\n" +
                "Continuez à consulter les nouvelles demandes de service correspondant à vos compétences :\n" +
                "%s/provider/service-requests\n\n" +
                "Cordialement,\n" +
                "L'équipe Eva Services",
                provider.getEvaUser().getFirstName(),
                serviceRequest.getTitle(),
                appBaseUrl
            )
        );
    }

    @Override
    @Async
    @Transactional(readOnly = true)
    public void sendAppointmentReminderNotification(Long serviceRequestId, int hoursBeforeAppointment) {
        log.info("Scheduling appointment reminder for service request ID: {} ({} hours before)", serviceRequestId, hoursBeforeAppointment);
        
        ServiceRequest serviceRequest = serviceRequestRepository.findById(serviceRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Service request not found with ID: " + serviceRequestId));
        
        LocalDateTime scheduledDate = serviceRequest.getScheduledDate();
        if (scheduledDate == null) {
            log.warn("Cannot send reminder for service request ID: {} as it has no scheduled date", serviceRequestId);
            return;
        }
        
        EvaClient client = serviceRequest.getClient();
        EvaProvider provider = serviceRequest.getSelectedProvider();
        
        if (provider == null) {
            log.warn("Cannot send reminder for service request ID: {} as it has no selected provider", serviceRequestId);
            return;
        }
        
        // Calculer la date et l'heure d'envoi du rappel
        LocalDateTime reminderTime = scheduledDate.minusHours(hoursBeforeAppointment);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm");
        
        // Planifier l'envoi du rappel au client
        CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(LocalDateTime.now().until(reminderTime, java.time.temporal.ChronoUnit.MILLIS));
                
                sendEmail(
                    client.getEvaUser().getEmail(),
                    "Rappel: Service prévu demain",
                    String.format(
                        "Bonjour %s,\n\n" +
                        "Nous vous rappelons que vous avez un service prévu :\n" +
                        "Service: %s\n" +
                        "Prestataire: %s %s\n" +
                        "Date et heure: %s\n" +
                        "Lieu: %s\n\n" +
                        "Pour voir les détails ou contacter le prestataire, cliquez sur ce lien:\n" +
                        "%s/client/service-requests/%d\n\n" +
                        "Cordialement,\n" +
                        "L'équipe Eva Services",
                        client.getEvaUser().getFirstName(),
                        serviceRequest.getTitle(),
                        provider.getEvaUser().getFirstName(),
                        provider.getEvaUser().getLastName(),
                        scheduledDate.format(formatter),
                        serviceRequest.getLocation(),
                        appBaseUrl,
                        serviceRequestId
                    )
                );
            } catch (InterruptedException e) {
                log.error("Reminder scheduling interrupted for service request ID: {}", serviceRequestId, e);
                Thread.currentThread().interrupt();
            }
        });
        
        // Planifier l'envoi du rappel au prestataire
        CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(LocalDateTime.now().until(reminderTime, java.time.temporal.ChronoUnit.MILLIS));
                
                sendEmail(
                    provider.getEvaUser().getEmail(),
                    "Rappel: Service prévu demain",
                    String.format(
                        "Bonjour %s,\n\n" +
                        "Nous vous rappelons que vous avez un service prévu :\n" +
                        "Service: %s\n" +
                        "Client: %s %s\n" +
                        "Date et heure: %s\n" +
                        "Lieu: %s\n\n" +
                        "Pour voir les détails ou contacter le client, cliquez sur ce lien:\n" +
                        "%s/provider/service-requests/%d\n\n" +
                        "Cordialement,\n" +
                        "L'équipe Eva Services",
                        provider.getEvaUser().getFirstName(),
                        serviceRequest.getTitle(),
                        client.getEvaUser().getFirstName(),
                        client.getEvaUser().getLastName(),
                        scheduledDate.format(formatter),
                        serviceRequest.getLocation(),
                        appBaseUrl,
                        serviceRequestId
                    )
                );
            } catch (InterruptedException e) {
                log.error("Reminder scheduling interrupted for service request ID: {}", serviceRequestId, e);
                Thread.currentThread().interrupt();
            }
        });
    }

    @Override
    @Async
    @Transactional(readOnly = true)
    public void sendReviewRequestNotification(Long serviceRequestId) {
        log.info("Sending review request notification for service request ID: {}", serviceRequestId);
        
        ServiceRequest serviceRequest = serviceRequestRepository.findById(serviceRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Service request not found with ID: " + serviceRequestId));
        
        if (serviceRequest.getStatus() != ServiceRequestStatus.COMPLETED) {
            log.warn("Cannot send review request for service request ID: {} as it is not completed", serviceRequestId);
            return;
        }
        
        EvaClient client = serviceRequest.getClient();
        EvaProvider provider = serviceRequest.getSelectedProvider();
        
        if (provider == null) {
            log.warn("Cannot send review request for service request ID: {} as it has no selected provider", serviceRequestId);
            return;
        }
        
        // Envoyer un email au client pour demander une évaluation
        sendEmail(
            client.getEvaUser().getEmail(),
            "Évaluez le service que vous avez reçu",
            String.format(
                "Bonjour %s,\n\n" +
                "Nous espérons que vous êtes satisfait(e) du service que vous avez reçu :\n" +
                "Service: %s\n" +
                "Prestataire: %s %s\n\n" +
                "Pourriez-vous prendre quelques minutes pour évaluer le prestataire ? Cela aidera d'autres utilisateurs à faire leur choix.\n" +
                "Pour laisser votre évaluation, cliquez sur ce lien:\n" +
                "%s/client/service-requests/%d/review\n\n" +
                "Cordialement,\n" +
                "L'équipe Eva Services",
                client.getEvaUser().getFirstName(),
                serviceRequest.getTitle(),
                provider.getEvaUser().getFirstName(),
                provider.getEvaUser().getLastName(),
                appBaseUrl,
                serviceRequestId
            )
        );
    }

    @Override
    @Async
    @Transactional(readOnly = true)
    public void sendProviderVerificationNotification(Long providerId) {
        log.info("Sending verification notification to provider ID: {}", providerId);
        
        EvaProvider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found with ID: " + providerId));
        
        if (!provider.isVerified()) {
            log.warn("Cannot send verification notification to provider ID: {} as they are not verified", providerId);
            return;
        }
        
        // Envoyer un email au prestataire
        sendEmail(
            provider.getEvaUser().getEmail(),
            "Votre compte prestataire a été vérifié",
            String.format(
                "Félicitations %s,\n\n" +
                "Nous sommes heureux de vous informer que votre compte prestataire a été vérifié. Vous pouvez maintenant commencer à proposer vos services.\n\n" +
                "Pour consulter les demandes de service correspondant à vos compétences, cliquez sur ce lien:\n" +
                "%s/provider/service-requests\n\n" +
                "Cordialement,\n" +
                "L'équipe Eva Services",
                provider.getEvaUser().getFirstName(),
                appBaseUrl
            )
        );
    }
    
    /**
     * Méthode utilitaire pour envoyer un email
     */
    private void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(supportEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            
            mailSender.send(message);
            log.debug("Email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Error sending email to: {}", to, e);
        }
    }
}