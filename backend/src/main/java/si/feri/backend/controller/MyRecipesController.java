
package si.feri.backend.controller;

import si.feri.backend.AppUser;
import si.feri.backend.Recipe;
import si.feri.backend.repository.RecipeRepository;
import si.feri.backend.repository.UserRepository;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
public class MyRecipesController {

    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;

    public MyRecipesController(
            RecipeRepository recipeRepository,
            UserRepository userRepository) {
        this.recipeRepository = recipeRepository;
        this.userRepository = userRepository;
    }

    // Pridobivanje receptov prijavljenega uporabnika
    @Operation(summary = "Vrne recepte trenutno prijavljenega uporabnika")
    @GetMapping("/api/me/recipes")
    public List<Recipe> getMyRecipes(Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Za ogled svojih receptov se morate prijaviti.");
        }

        AppUser user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Uporabnik ne obstaja."));

        return recipeRepository.findByOwnerId(user.getId());
    }
}
