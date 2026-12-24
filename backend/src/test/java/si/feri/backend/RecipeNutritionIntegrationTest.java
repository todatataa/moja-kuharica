package si.feri.backend;

import jakarta.persistence.EntityManager;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import si.feri.backend.repository.UserRepository;
import tools.jackson.databind.json.JsonMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RecipeNutritionIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired EntityManager db;

    // Integracijski test za preverjanje shranjevanja in urejanja
    // hranilnih vrednosti receptov, validacije negativnih vrednosti
    // ter preprečevanja nepooblaščenega urejanja.

    private MockHttpSession login() throws Exception {
        String name = "test-" + UUID.randomUUID();
        AppUser user = new AppUser();
        user.setUsername(name);
        user.setEmail(name + "@example.com");
        user.setPasswordHash(encoder.encode("test-password"));
        users.save(user);
        return (MockHttpSession) mvc.perform(post("/api/auth/login").contentType("application/json")
                .content(new JsonMapper().createObjectNode().put("username", name)
                        .put("password", "test-password").toString()))
                .andExpect(status().isOk()).andReturn().getRequest().getSession(false);
    }

    @Test
    void persistsNutritionAndProtectsChanges() throws Exception {
        var owner = login();
        String body = """
                {"title":"Juha","calories":450,"protein":25.5,"carbohydrates":50,"fat":15}
                """;
        var response = mvc.perform(post("/api/recipes").session(owner)
                        .contentType("application/json").content(body))
                .andExpect(status().isOk()).andReturn().getResponse();
        String url = "/api/recipes/" + new JsonMapper().readTree(response.getContentAsString()).get("id").asLong();
        db.flush();
        db.clear();
        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(jsonPath("$.calories").value(450.0))
                .andExpect(jsonPath("$.protein").value(25.5))
                .andExpect(jsonPath("$.carbohydrates").value(50.0))
                .andExpect(jsonPath("$.fat").value(15.0));

        mvc.perform(put(url).session(owner).contentType("application/json").content(body.replace("450", "-100")))
                .andExpect(status().isBadRequest());
        String edit = body.replace("25.5", "null").replace("15}", "0}");
        mvc.perform(put(url).session(login()).contentType("application/json").content(edit))
                .andExpect(status().isForbidden());
        db.flush();
        db.clear();
        mvc.perform(get(url)).andExpect(jsonPath("$.calories").value(450.0))
                .andExpect(jsonPath("$.fat").value(15.0));
        mvc.perform(put(url).session(owner).contentType("application/json").content(edit))
                .andExpect(status().isOk());
        db.flush();
        db.clear();
        mvc.perform(get(url)).andExpect(jsonPath("$.protein").doesNotExist())
                .andExpect(jsonPath("$.fat").value(0.0));
    }
}
