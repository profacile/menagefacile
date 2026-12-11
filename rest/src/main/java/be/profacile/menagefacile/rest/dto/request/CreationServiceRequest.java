package be.profacile.menagefacile.rest.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationServiceRequest(
        @NotBlank @Size(max = 100) String libelle,
        @NotNull @DecimalMin("0") @Digits(integer = 8, fraction = 2) BigDecimal tarifIndicatif,
        @NotNull @Positive Integer dureeMinHeures
) {}
