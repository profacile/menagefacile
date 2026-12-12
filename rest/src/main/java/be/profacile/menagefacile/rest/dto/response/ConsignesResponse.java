package be.profacile.menagefacile.rest.dto.response;

/**
 * Uniquement après PrestationService.consulterConsignesAcces ; ne pas journaliser ni mettre en
 * cache.
 */
public record ConsignesResponse(
        String consignes
) {
    @Override
    public String toString() {
        return "Données confidentielles";
    }
}
