
package si.feri.backend;

import si.feri.backend.repository.RecipeRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecipeSuggestionServiceTest {

    @Mock
    private RecipeRepository recipeRepository;

    @InjectMocks
    private RecipeSuggestionService suggestionService;

    // Pomozna metoda za ustvarjanje testnih receptov
    private Recipe createRecipe(String title, String ingredients) {
        Recipe recipe = new Recipe();
        recipe.setTitle(title);
        recipe.setIngredients(ingredients);
        return recipe;
    }

    // TEST 1: Normalizacija sestavin
    @Test
    void shouldNormalizeIngredients() {

        Set<String> result = suggestionService.normalizeIngredients(
                " JAJCA, mleko,  olivno    OLJE  , jajca "
        );

        assertEquals(
                Set.of("jajca", "mleko", "olivno olje"),
                result
        );
    }

    // TEST 2: Prazen vnos in null
    @Test
    void shouldHandleEmptyIngredients() {

        assertTrue(
                suggestionService.normalizeIngredients("").isEmpty()
        );

        assertTrue(
                suggestionService.normalizeIngredients("   ").isEmpty()
        );

        assertTrue(
                suggestionService.normalizeIngredients(null).isEmpty()
        );
    }

    // TEST 3: Predlaganje ustreznih receptov
    @Test
    void shouldSuggestMatchingRecipes() {

        Recipe pancakes = createRecipe(
                "Palacinke", "jajca, mleko, moka"
        );

        Recipe milkshake = createRecipe(
                "Mlecni napitek", "mleko"
        );

        Recipe omelette = createRecipe(
                "Omleta", "jajca, sir"
        );

        when(recipeRepository.findAll())
                .thenReturn(List.of(pancakes, milkshake, omelette));

        List<Recipe> result = suggestionService.suggestRecipes(
                "jajca, mleko, moka"
        );

        assertEquals(2, result.size());
        assertEquals(List.of(pancakes, milkshake), result);

        verify(recipeRepository).findAll();
    }

    // TEST 4: Ujemanje ne glede na velikost crk in presledke
    @Test
    void shouldIgnoreCaseAndWhitespace() {

        Recipe recipe = createRecipe(
                "Omleta", "  JAJCA,   Mleko  "
        );

        when(recipeRepository.findAll())
                .thenReturn(List.of(recipe));

        List<Recipe> result = suggestionService.suggestRecipes(
                " jajca,  MLEKO "
        );

        assertEquals(1, result.size());
        assertEquals(recipe, result.get(0));
    }

    // TEST 5: Noben recept ne ustreza sestavinam
    @Test
    void shouldReturnEmptyListWhenNoRecipesMatch() {

        Recipe pancakes = createRecipe(
                "Palacinke", "jajca, mleko, moka"
        );

        Recipe omelette = createRecipe(
                "Omleta", "jajca, sir"
        );

        when(recipeRepository.findAll())
                .thenReturn(List.of(pancakes, omelette));

        List<Recipe> result = suggestionService.suggestRecipes(
                "paradiznik"
        );

        assertTrue(result.isEmpty());
    }

    // TEST 6: Prazen seznam razpolozljivih sestavin
    @Test
    void shouldReturnEmptyListForEmptyInput() {

        List<Recipe> result = suggestionService.suggestRecipes("  ");

        assertTrue(result.isEmpty());

        verify(recipeRepository, never()).findAll();
    }

    // TEST 7: Recept brez podatkov o sestavinah
    @Test
    void shouldIgnoreRecipesWithoutIngredients() {

        Recipe emptyRecipe = createRecipe("Prazen recept", null);
        Recipe validRecipe = createRecipe("Omleta", "jajca");

        when(recipeRepository.findAll())
                .thenReturn(List.of(emptyRecipe, validRecipe));

        List<Recipe> result = suggestionService.suggestRecipes(
                "jajca"
        );

        assertEquals(List.of(validRecipe), result);
    }
}
