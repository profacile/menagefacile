package be.profacile.menagefacile.domain.dto.request;

import java.math.BigDecimal;

/** DTO d’entrée partagé par le contrôleur REST et le service. */
public record CreationServiceRequest(String libelle, BigDecimal tarifIndicatif, Integer dureeMinHeures) {
}
