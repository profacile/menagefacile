package be.profacile.menagefacile.rest.dto.request;

import be.profacile.menagefacile.domain.model.TypeLogement;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record EditionAdresseRequest(
        @Size(max = 150) @Pattern(regexp = "(?s).*\\S.*") String rue,
        @Pattern(regexp = "[0-9]{4}") @Pattern(regexp = "(?s).*\\S.*") String codePostal,
        @Size(max = 80) @Pattern(regexp = "(?s).*\\S.*") String ville,
        TypeLogement typeLogement,
        @Positive Integer surfaceM2,
        @Positive Integer nbPieces,
        Boolean animaux,
        String consignesAcces
) {
    @Override
    public String toString() {
        return "Données confidentielles";
    }
}
