package be.profacile.menagefacile.rest.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Action : les scalaires validés sont passés au service, sans entité artificielle. */
public record EvaluationPrestationRequest(
        @NotNull @Min(1) @Max(5) Integer note,
        String commentaire
) {}
