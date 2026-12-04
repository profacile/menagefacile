package be.profacile.menagefacile.rest.dto.request;

import be.profacile.menagefacile.domain.model.TypeLogement;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record EditionAdresseRequest(String rue, String codePostal, String ville, TypeLogement typeLogement, Integer surfaceM2, Integer nbPieces, Boolean animaux, String consignesAcces) {
}
