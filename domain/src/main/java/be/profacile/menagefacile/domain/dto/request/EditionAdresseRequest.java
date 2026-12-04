package be.profacile.menagefacile.domain.dto.request;

import be.profacile.menagefacile.domain.model.TypeLogement;

/** DTO d’entrée partagé par le contrôleur REST et le service. */
public record EditionAdresseRequest(String rue, String codePostal, String ville, TypeLogement typeLogement, Integer surfaceM2, Integer nbPieces, Boolean animaux, String consignesAcces) {
}
