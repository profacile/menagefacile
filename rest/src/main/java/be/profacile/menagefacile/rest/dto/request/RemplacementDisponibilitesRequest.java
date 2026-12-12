package be.profacile.menagefacile.rest.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RemplacementDisponibilitesRequest(
        @NotNull @Size(max = 100) List<@NotNull @Valid PlageDisponibiliteRequest> plages
) {}
