package si.feri.backend.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import si.feri.backend.IngredientScalingService;
import si.feri.backend.RecipeIngredient;
import si.feri.backend.repository.RecipeRepository;

@RestController
public class IngredientScalingController {
    private final RecipeRepository recipes;
    private final IngredientScalingService service;

    public IngredientScalingController(RecipeRepository recipes, IngredientScalingService service) {
        this.recipes = recipes;
        this.service = service;
    }

    public record ScaledRecipe(int baseServings, int servings, List<RecipeIngredient> ingredientDetails) {}

    @GetMapping("/api/recipes/{id}/scaled")
    public ScaledRecipe scaled(@PathVariable Long id, @RequestParam int servings) {
        if (servings <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Število porcij mora biti pozitivno.");
        }
        var recipe = recipes.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Recept ne obstaja."));
        Integer base = recipe.getBaseServings();
        if (base == null || base <= 0 || recipe.getIngredientDetails().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Recept nima podatkov za preračun.");
        }
        // Vedno izhajamo iz shranjenega recepta. Izračun se ne zapisuje v bazo.
        var items = recipe.getIngredientDetails().stream()
                .map(item -> item.quantity() == null || servings == base ? item :
                        new RecipeIngredient(item.name(),
                                service.scaleQuantity(item.quantity(), base, servings), item.unit()))
                .toList();
        return new ScaledRecipe(base, servings, items);
    }
}
