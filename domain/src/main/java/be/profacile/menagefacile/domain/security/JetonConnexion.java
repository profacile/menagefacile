package be.profacile.menagefacile.domain.security;

/** Résultat métier ; indépendant des DTO HTTP. */
public record JetonConnexion(
        String valeur,
        long dureeSecondes
) {
    @Override
    public String toString() {
        return "JetonConnexion[confidentiel]";
    }
}
