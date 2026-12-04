package be.profacile.menagefacile.domain.service.command;

import java.math.BigDecimal;

/** Données métier : le mapper REST construit cette commande après validation HTTP. */
public record CreationService(String libelle, BigDecimal tarifIndicatif, Integer dureeMinHeures) {
}
