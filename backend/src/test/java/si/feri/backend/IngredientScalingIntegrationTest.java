package si.feri.backend;

import jakarta.persistence.EntityManager;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
class IngredientScalingIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired EntityManager db;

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

    private static final String BODY = """
            {"title":"Palačinke","baseServings":2,"ingredientDetails":[
              {"name":"moka","quantity":200,"unit":"g"},
              {"name":"mleko","quantity":500,"unit":"ml"},
              {"name":"jajca","quantity":3,"unit":"kos"},
              {"name":"sol po okusu"}]}
            """;

    private String create(MockHttpSession owner, String body) throws Exception {
        var result = mvc.perform(post("/api/recipes").session(owner).contentType("application/json").content(body))
                .andExpect(status().isOk()).andReturn().getResponse();
        db.flush();
        db.clear();
        return "/api/recipes/" + new JsonMapper().readTree(result.getContentAsString()).get("id").asLong();
    }

    @Test
    void savesAndScalesWithoutOverwritingOriginal() throws Exception {
        String url = create(login(), BODY);
        mvc.perform(get(url + "/scaled?servings=4")).andExpect(status().isOk())
                .andExpect(jsonPath("$.baseServings").value(2))
                .andExpect(jsonPath("$.servings").value(4))
                .andExpect(jsonPath("$.ingredientDetails[0].name").value("moka"))
                .andExpect(jsonPath("$.ingredientDetails[0].quantity").value(400.0))
                .andExpect(jsonPath("$.ingredientDetails[0].unit").value("g"))
                .andExpect(jsonPath("$.ingredientDetails[1].quantity").value(1000.0))
                .andExpect(jsonPath("$.ingredientDetails[2].quantity").value(6.0))
                .andExpect(jsonPath("$.ingredientDetails[3].name").value("sol po okusu"))
                .andExpect(jsonPath("$.ingredientDetails[3].quantity").doesNotExist());
        mvc.perform(get(url + "/scaled?servings=1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.ingredientDetails[2].quantity").value(1.5));
        db.flush();
        db.clear();
        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(jsonPath("$.baseServings").value(2))
                .andExpect(jsonPath("$.ingredientDetails[0].quantity").value(200.0))
                .andExpect(jsonPath("$.ingredients").value("200 g moka, 500 ml mleko, 3 kos jajca, sol po okusu"));
    }

    @Test
    void editsAndRoundsOnlyWhenScaling() throws Exception {
        var owner = login();
        String url = create(owner, BODY);
        mvc.perform(put(url).session(owner).contentType("application/json").content("""
                {"title":"Juha","baseServings":3,"ingredientDetails":[{"name":"voda","quantity":1.005,"unit":"l"}]}
                """)).andExpect(status().isOk());
        db.flush();
        db.clear();
        mvc.perform(get(url + "/scaled?servings=3")).andExpect(status().isOk())
                .andExpect(jsonPath("$.ingredientDetails.length()").value(1))
                .andExpect(jsonPath("$.ingredientDetails[0].quantity").value(1.005));
        mvc.perform(get(url + "/scaled?servings=1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.ingredientDetails[0].quantity").value(0.34));
    }

    @Test
    void upgradesTextRecipeAndMatchesSuggestionsByName() throws Exception {
        var owner = login();
        String url = create(owner, "{\"title\":\"Juha\",\"ingredients\":\"1 ščepec sol\"}");
        mvc.perform(put(url).session(owner).contentType("application/json").content("""
                {"title":"Juha","baseServings":2,"ingredientDetails":[{"name":"sol","quantity":1,"unit":"ščepec"}]}
                """)).andExpect(status().isOk());
        db.flush();
        db.clear();
        mvc.perform(get(url + "/scaled?servings=4")).andExpect(status().isOk())
                .andExpect(jsonPath("$.ingredientDetails[0].quantity").value(2.0));
        String id = url.substring(url.lastIndexOf('/') + 1);
        mvc.perform(get("/api/recipes/suggestions").param("ingredients", "sol"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[?(@.id == " + id + ")]").isNotEmpty());
    }

    @Test
    void oldRecipesAreReadableButCannotBeScaled() throws Exception {
        String url = create(login(), "{\"title\":\"Juha\",\"ingredients\":\"sol\"}");
        mvc.perform(get(url)).andExpect(status().isOk()).andExpect(jsonPath("$.ingredients").value("sol"));
        mvc.perform(get(url + "/scaled?servings=2")).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "1.5", "abc", ""})
    void rejectsInvalidServings(String value) throws Exception {
        mvc.perform(get("/api/recipes/1/scaled").param("servings", value)).andExpect(status().isBadRequest());
    }

    @Test
    void rejectsMissingServingsAndMissingRecipe() throws Exception {
        mvc.perform(get("/api/recipes/1/scaled")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/recipes/-1/scaled?servings=2")).andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidBaseAndIngredients() throws Exception {
        var owner = login();
        for (String body : new String[]{BODY.replace(":2,", ":0,"), BODY.replace(":2,", ":1.5,"),
                BODY.replace("200", "-1"), BODY.replace("moka", " ")}) {
            mvc.perform(post("/api/recipes").session(owner).contentType("application/json").content(body))
                    .andExpect(status().isBadRequest());
        }
    }
}
