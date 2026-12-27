package si.feri.backend.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import si.feri.backend.RecipeSuggestionService;

@RestController
public class RecipeSuggestionController {
    private final RecipeSuggestionService service;

    public RecipeSuggestionController(RecipeSuggestionService service) {
        this.service = service;
    }

    public record Suggestion(Long id, String title) {}

    @GetMapping("/api/recipes/suggestions")
    public List<Suggestion> suggest(@RequestParam String ingredients) {
        if (ingredients.replace(",", "").isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vnesite vsaj eno sestavino.");
        }
        return service.suggestRecipes(ingredients).stream()
                .map(recipe -> new Suggestion(recipe.getId(), recipe.getTitle()))
                .toList();
    }
}
