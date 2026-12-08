package si.feri.backend;

import si.feri.backend.repository.UserRepository;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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

    @Test
    void editsListAndItemsAndPersistsChanges() throws Exception {
        MockHttpSession owner = login();
        String id = createList(owner);
        String url = LISTS + "/" + id;
        mvc.perform(put(url).session(owner).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  Nakup za vikend  \",\"shoppingDate\":\"2027-01-16\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Nakup za vikend"))
                .andExpect(jsonPath("$.shoppingDate").value("2027-01-16"))
                .andExpect(jsonPath("$.items.length()").value(2));
        String item = new JsonMapper().readTree(mvc.perform(post(url + "/items").session(owner)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\" Kruh \",\"quantity\":\"1\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getContentAsString()).get("id").asText();
        mvc.perform(put(url + "/items/" + item).session(owner).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Polnozrnati kruh\",\"quantity\":\"2\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.quantity").value("2"));
        entityManager.flush();
        entityManager.clear();
        mvc.perform(get(url).session(owner)).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Nakup za vikend"))
                .andExpect(jsonPath("$.items[2].name").value("Polnozrnati kruh"))
                .andExpect(jsonPath("$.items[2].quantity").value("2"));
        mvc.perform(delete(url + "/items/" + item).session(owner)).andExpect(status().isNoContent());
        entityManager.flush();
        entityManager.clear();
        mvc.perform(get(url).session(owner)).andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2));
    }

    @Test
    void rejectsInvalidEdits() throws Exception {
        MockHttpSession owner = login();
        String url = LISTS + "/" + createList(owner);
        for (String name : new String[]{"", "   ", "x".repeat(101)}) {
            String body = new JsonMapper().createObjectNode().put("name", name).put("quantity", "1").toString();
            mvc.perform(put(url).session(owner).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
            mvc.perform(post(url + "/items").session(owner).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
        String invalidQuantity = new JsonMapper().createObjectNode().put("name", "Kruh")
                .put("quantity", "x".repeat(51)).toString();
        mvc.perform(post(url + "/items").session(owner).contentType(MediaType.APPLICATION_JSON).content(invalidQuantity))
                .andExpect(status().isBadRequest());
        mvc.perform(get(url).session(owner)).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Tedenski nakup"))
                .andExpect(jsonPath("$.items.length()").value(2));
    }

    @Test
    void editingRequiresAuthenticationAndOwnership() throws Exception {
        MockHttpSession owner = login();
        String url = LISTS + "/" + createList(owner);
        String body = "{\"name\":\"Nov naslov\"}";
        mvc.perform(get(url)).andExpect(status().isUnauthorized());
        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());
        MockHttpSession other = login();
        mvc.perform(get(url).session(other)).andExpect(status().isForbidden());
        mvc.perform(put(url).session(other).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(post(url + "/items").session(other).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(get(url).session(owner)).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Tedenski nakup"))
                .andExpect(jsonPath("$.items.length()").value(2));
    }

    private String createList(MockHttpSession owner) throws Exception {
        String result = mvc.perform(post(LISTS).session(owner).contentType(MediaType.APPLICATION_JSON).content(SHOPPING_LIST))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return new JsonMapper().readTree(result).get("id").asText();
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
