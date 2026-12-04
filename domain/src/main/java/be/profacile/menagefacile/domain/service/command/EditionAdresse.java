package be.profacile.menagefacile.domain.service.command;

import be.profacile.menagefacile.domain.model.TypeLogement;

/** Données métier : le mapper REST construit cette commande après validation HTTP. */
public record EditionAdresse(String rue, String codePostal, String ville, TypeLogement typeLogement, Integer surfaceM2, Integer nbPieces, Boolean animaux, String consignesAcces) {
}
