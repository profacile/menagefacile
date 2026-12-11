package be.profacile.menagefacile;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** Le futur contrôleur ne doit pas rendre les routes privées anonymes. */
@SpringBootTest
@AutoConfigureMockMvc
class SocleHttpTest {
    @Autowired MockMvc mvc;

    @Test
    void routePriveeExigeUneAuthentification() throws Exception {
        mvc.perform(get("/api/mon-profil")).andExpect(status().isUnauthorized());
    }

    @Test
    void fauxJetonRefuse() throws Exception {
        mvc.perform(get("/api/mon-profil").header("Authorization", "Bearer invalide"))
                .andExpect(status().isUnauthorized());
    }
}
