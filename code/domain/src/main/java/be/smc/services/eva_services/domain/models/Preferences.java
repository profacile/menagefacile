package be.smc.services.eva_services.domain.models;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Preferences {
    private boolean notificationEmail;
    private boolean notificationSMS;
    private boolean autoAcceptOffers;
}
