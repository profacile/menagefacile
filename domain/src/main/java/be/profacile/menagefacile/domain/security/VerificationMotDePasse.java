package be.profacile.menagefacile.domain.security;

public interface VerificationMotDePasse {
    boolean verifier(String saisie, String hash);
}
