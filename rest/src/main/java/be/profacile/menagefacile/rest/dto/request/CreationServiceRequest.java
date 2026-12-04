package be.profacile.menagefacile.rest.dto.request;

import java.math.BigDecimal;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationServiceRequest(String libelle, BigDecimal tarifIndicatif, Integer dureeMinHeures) {
}
