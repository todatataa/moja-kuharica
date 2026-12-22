
package si.feri.backend;

import si.feri.backend.repository.RecipeRepository;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RecipeSuggestionService {

    private final RecipeRepository recipeRepository;

    public RecipeSuggestionService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    // Pretvorba besedila sestavin v urejeno množico
    public Set<String> normalizeIngredients(String ingredients) {

        if (ingredients == null || ingredients.isBlank()) {
            return Set.of();
        }

        return Arrays.stream(ingredients.split(","))
                .map(String::trim)
                .map(s -> s.replaceAll("\\s+", " "))
                .map(s -> s.toLowerCase(Locale.ROOT))
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }

    // Predlaganje receptov glede na razpoložljive sestavine
    public List<Recipe> suggestRecipes(String ingredients) {

        Set<String> available = normalizeIngredients(ingredients);

        if (available.isEmpty()) {
            return List.of();
        }

        return recipeRepository.findAll()
                .stream()
                .filter(recipe -> {
                    Set<String> required =
                            normalizeIngredients(recipe.getIngredients());

                    return !required.isEmpty()
                            && available.containsAll(required);
                })
                .toList();
    }
}
