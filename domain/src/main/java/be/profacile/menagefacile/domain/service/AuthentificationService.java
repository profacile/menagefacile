package be.profacile.menagefacile.domain.service;

import be.profacile.menagefacile.domain.security.JetonConnexion;

public interface AuthentificationService {
    JetonConnexion connecter(String email, String motDePasse);
}
