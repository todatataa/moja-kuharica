package si.feri.backend;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ShoppingListTests {
    private static final String LISTS = "/api/shopping-lists";
    private static final String SHOPPING_LIST = """
            {"name":"  Tedenski nakup  ","shoppingDate":"2027-01-15",
             "items":[{"name":"Mleko","quantity":"2 l"},{"name":"Moka","quantity":"500 g"}]}
            """;

    @Autowired private MockMvc mvc;
    @Autowired private UserRepository users;
    @Autowired private PasswordEncoder passwords;
    @Autowired private EntityManager entityManager;

    @Test
    void savesDateAndItemsAndOnlyListsThemForTheOwner() throws Exception {
        MockHttpSession owner = login();
        mvc.perform(post(LISTS).session(owner).contentType(MediaType.APPLICATION_JSON).content(SHOPPING_LIST))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.items[0].id").isNumber());

        entityManager.flush();
        entityManager.clear();
        mvc.perform(get(LISTS).session(owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Tedenski nakup"))
                .andExpect(jsonPath("$[0].shoppingDate").value("2027-01-15"))
                .andExpect(jsonPath("$[0].items[0].name").value("Mleko"))
                .andExpect(jsonPath("$[0].items[0].quantity").value("2 l"))
                .andExpect(jsonPath("$[0].items[1].quantity").value("500 g"));

        mvc.perform(get(LISTS).session(login()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void requiresLoginAndRejectsIncompleteLists() throws Exception {
        mvc.perform(post(LISTS).contentType(MediaType.APPLICATION_JSON).content(SHOPPING_LIST))
                .andExpect(status().isUnauthorized());
        mvc.perform(get(LISTS)).andExpect(status().isUnauthorized());

        MockHttpSession owner = login();
        for (String invalid : new String[]{
                SHOPPING_LIST.replace("  Tedenski nakup  ", " "),
                SHOPPING_LIST.replace("  Tedenski nakup  ", "a".repeat(101)),
                SHOPPING_LIST.replace("\"2027-01-15\"", "null"),
                SHOPPING_LIST.replace("2 l", " ")
        }) {
            mvc.perform(post(LISTS).session(owner).contentType(MediaType.APPLICATION_JSON).content(invalid))
                    .andExpect(status().isBadRequest());
        }
        mvc.perform(get(LISTS).session(owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    private MockHttpSession login() throws Exception {
        String username = "shopping-" + UUID.randomUUID();
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setPasswordHash(passwords.encode("test-password"));
        users.save(user);

        var credentials = new JsonMapper().createObjectNode()
                .put("username", username).put("password", "test-password");
        return (MockHttpSession) mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(credentials.toString()))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);
    }
}
