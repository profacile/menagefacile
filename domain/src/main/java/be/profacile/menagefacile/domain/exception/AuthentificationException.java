package be.profacile.menagefacile.domain.exception;

public class AuthentificationException extends RuntimeException {
    public AuthentificationException() {
        super("Identifiants invalides");
    }
}
