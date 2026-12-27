
package si.feri.backend;

import si.feri.backend.repository.RecipeRepository;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.regex.Pattern;

@Service
public class RecipeSuggestionService {

    // Obrazec za porcije shrani npr. "200 g moka". Primerjamo samo naziv.
    private static final Pattern QUANTITY_PREFIX = Pattern.compile(
            "^\\d+(?:\\.\\d+)?\\s*(?:(?:mg|g|dag|dkg|kg|ml|cl|dl|l|kos|kosi|kosov|žlica|žlici|žlice|žlic|žlička|žličke|žličk)\\.?\\s+|\\s+)(?=\\S)");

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
                .map(s -> QUANTITY_PREFIX.matcher(s).replaceFirst(""))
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
                    // Pri strukturiranih receptih enote niso del naziva sestavine.
                    String names = recipe.getIngredientDetails().isEmpty() ? recipe.getIngredients()
                            : recipe.getIngredientDetails().stream()
                                    .map(RecipeIngredient::name).collect(Collectors.joining(","));
                    Set<String> required = normalizeIngredients(names);

                    return !required.isEmpty()
                            && available.containsAll(required);
                })
                .toList();
    }
}
