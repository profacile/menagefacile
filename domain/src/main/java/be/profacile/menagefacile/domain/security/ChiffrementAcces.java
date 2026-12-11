package be.profacile.menagefacile.domain.security;

/** Port de protection des consignes ; aucune clé ni dépendance HTTP dans le domaine. */
public interface ChiffrementAcces {
    String chiffrer(String clair);

    String dechiffrer(String chiffre);
}
