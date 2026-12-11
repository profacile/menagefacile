package be.profacile.menagefacile.rest.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Action : les scalaires validés sont passés au service, sans entité artificielle. */
public record AffectationPrestationRequest(
        @NotNull @Positive Long aideId
) {}
