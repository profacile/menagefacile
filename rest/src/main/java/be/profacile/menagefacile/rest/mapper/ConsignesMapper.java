package be.profacile.menagefacile.rest.mapper;

import be.profacile.menagefacile.rest.dto.response.ConsignesResponse;

import org.springframework.stereotype.Component;

@Component
public class ConsignesMapper {
    public ConsignesResponse toResponse(String consignes) {
        return new ConsignesResponse(consignes);
    }
}
