package si.feri.backend;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import si.feri.backend.repository.RecipeRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RecipeSuggestionIntegrationTest {
    private static final String URL = "/api/recipes/suggestions";

    @Autowired MockMvc mvc;
    @Autowired RecipeRepository recipes;

    private Recipe save(String title, String ingredients) {
        Recipe recipe = new Recipe();
        recipe.setTitle(title);
        recipe.setIngredients(ingredients);
        return recipes.save(recipe);
    }

    @Test
    void returnsOnlyRecipesWithAllIngredientsRegardlessOfCaseAndSpaces() throws Exception {
        String suffix = UUID.randomUUID().toString();
        Recipe match = save("Palačinke", "moka-" + suffix + ", mleko-" + suffix);
        save("Palačinke z jajci", match.getIngredients() + ", jajca");

        mvc.perform(get(URL).param("ingredients", " MLEKO-" + suffix + " ,  moka-" + suffix + " "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(match.getId().intValue()))
                .andExpect(jsonPath("$[0].title").value("Palačinke"));
    }

    @Test
    void findsRecipeByNamesWithoutChangingStoredQuantities() throws Exception {
        Recipe pancakes = save("Palacinke", "200 g moka, 500 ml mleko, 3 kos jajca");
        String path = "$[?(@.id == " + pancakes.getId() + ")]";
        mvc.perform(get(URL).param("ingredients", "moka, mleko, jajca"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(path).isNotEmpty());
        mvc.perform(get(URL).param("ingredients", "moka, mleko"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(path).isEmpty());
        mvc.perform(get("/api/recipes/{id}", pancakes.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ingredients").value("200 g moka, 500 ml mleko, 3 kos jajca"));
    }

    @Test
    void returnsEmptyListWhenNothingMatches() throws Exception {
        mvc.perform(get(URL).param("ingredients", UUID.randomUUID().toString()))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void rejectsMissingParameter() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", ", ,,"})
    void rejectsEmptyIngredients(String input) throws Exception {
        mvc.perform(get(URL).param("ingredients", input)).andExpect(status().isBadRequest());
    }
}
