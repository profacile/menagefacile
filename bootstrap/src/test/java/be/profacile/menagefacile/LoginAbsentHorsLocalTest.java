package be.profacile.menagefacile;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import be.profacile.menagefacile.domain.service.AuthentificationService;
import be.profacile.menagefacile.domain.service.InitialisationLocaleService;
import be.profacile.menagefacile.local.ChiffrementLocalConfiguration;
import be.profacile.menagefacile.rest.controller.AuthentificationController;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LoginAbsentHorsLocalTest {
    @Autowired ApplicationContext context;
    @Autowired MockMvc mvc;

    @Test
    void aucuneAuthentificationLocaleActiveParDefaut() throws Exception {
        assertTrue(context.getBeansOfType(AuthentificationController.class).isEmpty());
        assertTrue(context.getBeansOfType(AuthentificationService.class).isEmpty());
        assertTrue(context.getBeansOfType(InitialisationLocaleService.class).isEmpty());
        assertTrue(context.getBeansOfType(ChiffrementLocalConfiguration.class).isEmpty());
        mvc.perform(post("/api/auth/login")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/services")).andExpect(status().isOk());
    }
}
