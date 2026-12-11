package be.profacile.menagefacile.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Action : les scalaires validés sont passés au service, sans entité artificielle. */
public record AjoutZoneRequest(
        @NotBlank @Pattern(regexp = "[0-9]{4}") String codePostal
) {}
