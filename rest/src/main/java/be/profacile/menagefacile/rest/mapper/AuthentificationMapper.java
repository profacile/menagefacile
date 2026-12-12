package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.domain.security.JetonConnexion;
import be.profacile.menagefacile.rest.dto.response.ConnexionResponse;

import org.springframework.stereotype.Component;

@Component
public class AuthentificationMapper {
    public ConnexionResponse toResponse(JetonConnexion jeton) {
        return new ConnexionResponse(jeton.valeur(), "Bearer", jeton.dureeSecondes());
    }
}
