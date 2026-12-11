package be.profacile.menagefacile.rest.dto.response;


import java.time.LocalDate;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record IndisponibiliteResponse(
        Long id,
        LocalDate dateDebut,
        LocalDate dateFin,
        String motif
) {}
