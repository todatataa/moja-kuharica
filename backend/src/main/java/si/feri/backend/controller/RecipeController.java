package si.feri.backend.controller;

import si.feri.backend.AppUser;
import si.feri.backend.PagedResponse;
import si.feri.backend.repository.RatingRepository;
import si.feri.backend.Recipe;
import si.feri.backend.RecipeIngredient;
import java.util.stream.Collectors;
import si.feri.backend.repository.RecipeRepository;
import si.feri.backend.repository.UserRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.JsonNode;

import java.util.Set;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private static final Set<String> SORTABLE = Set.of("id", "title", "preparationTimeMinutes");

    private final RecipeRepository repository;
    private final UserRepository userRepository;

    private final RatingRepository ratingRepository;
    private final EntityManager entityManager;

    public RecipeController(RecipeRepository repository, UserRepository userRepository,
                            RatingRepository ratingRepository, EntityManager entityManager) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.ratingRepository = ratingRepository;
        this.entityManager = entityManager;
    }

    private Long currentUserId(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .map(AppUser::getId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Uporabnik ne obstaja več."));
    }

    // Recept sme spreminjati njegov avtor. Stari recepti brez avtorja so odprti za vse prijavljene.
    private void requireOwner(Recipe recipe, Long userId) {
        if (recipe.getOwnerId() != null && !recipe.getOwnerId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Recept lahko ureja ali briše samo njegov avtor.");
        }
    }

    // Preverjanje hranilnih vrednosti recepta
    private void validateNutrition(Recipe recipe) {

        if ((recipe.getCalories() != null &&
                recipe.getCalories().compareTo(BigDecimal.ZERO) < 0)

                || (recipe.getProtein() != null &&
                recipe.getProtein().compareTo(BigDecimal.ZERO) < 0)

                || (recipe.getCarbohydrates() != null &&
                recipe.getCarbohydrates().compareTo(BigDecimal.ZERO) < 0)

                || (recipe.getFat() != null &&
                recipe.getFat().compareTo(BigDecimal.ZERO) < 0)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Hranilne vrednosti ne smejo biti negativne."
            );
        }
    }



    private void prepareIngredients(Recipe recipe) {
        var items = recipe.getIngredientDetails();
        Integer base = recipe.getBaseServings();
        if (base == null && items.isEmpty()) return; // Stari besedilni recept
        if (base == null || base <= 0 || items.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Vnesite pozitivno število porcij in vsaj eno sestavino.");
        }
        for (RecipeIngredient item : items) {
            if (item == null || item.name().isBlank() || item.name().length() > 255 || item.unit().length() > 255) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Neveljaven naziv ali enota sestavine.");
            }
            BigDecimal q = item.quantity();
            if (q != null && (q.signum() < 0 || q.stripTrailingZeros().scale() > 10 || q.precision() - q.scale() > 14)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Neveljavna količina sestavine.");
            }
        }
        // Besedilni zapis uporabljata tudi iskanje in prikaz starejših receptov.
        String text = items.stream().map(RecipeIngredient::asText).collect(Collectors.joining(", "));
        if (text.length() > 4000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seznam sestavin je predolg.");
        }
        recipe.setIngredients(text);
    }

    // CREATE
    @Operation(summary = "Doda nov recept")
    @PostMapping
    public Recipe create(@RequestBody Recipe recipe,
                         Authentication authentication) {

        recipe.setId(null);
        recipe.setOwnerId(currentUserId(authentication));

        // Preverimo hranilne vrednosti pred shranjevanjem
        validateNutrition(recipe);
        prepareIngredients(recipe);

        return repository.save(recipe);
    }


    // READ vsi
    @Operation(summary = "Vrne recepte z iskanjem, paginacijo in razvrščanjem")
    @GetMapping
    public PagedResponse<Recipe> getAll(
            @Parameter(description = "Iskalni niz (išče po naslovu in sestavinah)")
            @RequestParam(defaultValue = "") String q, //za search string iz urla npr jaja
            @Parameter(description = "Številka strani (začne se pri 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Število receptov na stran")
            @RequestParam(defaultValue = "5") int size,
            @Parameter(description = "Polje razvrščanja: id, title ali preparationTimeMinutes")
            @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Smer razvrščanja: asc ali desc")
            @RequestParam(defaultValue = "desc") String direction) {

        String sortField = SORTABLE.contains(sortBy) ? sortBy : "id";
        Sort.Direction dir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = Sort.by(dir, sortField);
        if (!sortField.equals("id")) {
            sort = sort.and(Sort.by(Sort.Direction.ASC, "id"));
        }

        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), sort);
        String term = q.trim();

        Page<Recipe> result = repository
                .findByTitleContainingIgnoreCaseOrIngredientsContainingIgnoreCase(term, term, pageable);

        return new PagedResponse<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages());
    }

    // READ - jedan
    @Operation(summary = "Vrne en recept po id-ju")
    @GetMapping("/{id}")
    public ResponseEntity<Recipe> getOne(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Odda oceno recepta od 1 do 5 (enkrat na uporabnika)")
    @PutMapping("/{id}/rating")
    @Transactional
    public Recipe rate(@PathVariable Long id, @RequestBody(required = false) JsonNode body,
                       Authentication authentication) {
        JsonNode value = body == null ? null : body.get("value");
        if (value == null || !value.isIntegralNumber() || !value.canConvertToInt()
                || value.intValue() < 1 || value.intValue() > 5) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Ocena mora biti celo število med 1 in 5.");
        }

        Long userId = currentUserId(authentication);
        Recipe recipe = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recept ne obstaja."));
        if (userId.equals(recipe.getOwnerId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Svojega recepta ne moreš oceniti.");
        }
        if (ratingRepository.insertRating(id, userId, value.intValue()) == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ta recept si že ocenil/a.");
        }

        entityManager.refresh(recipe);
        return recipe;
    }

    // UPDATE
    @Operation(summary = "Posodobi obstoječi recept (samo avtor)")
    @PutMapping("/{id}")
    public ResponseEntity<Recipe> update(@PathVariable Long id, @RequestBody Recipe updated,
                                         Authentication authentication) {
        Long userId = currentUserId(authentication);
        return repository.findById(id)
                .map(existing -> {
                    requireOwner(existing, userId);
                    validateNutrition(updated);
                    prepareIngredients(updated);
                    existing.copyPortionsFrom(updated);
                    existing.setTitle(updated.getTitle());
                    existing.setDescription(updated.getDescription());
                    existing.setIngredients(updated.getIngredients());
                    existing.setInstructions(updated.getInstructions());
                    existing.setPreparationTimeMinutes(updated.getPreparationTimeMinutes());
                    // Posodobitev hranilnih vrednosti na eno porcijo
                    existing.setCalories(updated.getCalories());
                    existing.setProtein(updated.getProtein());
                    existing.setCarbohydrates(updated.getCarbohydrates());
                    existing.setFat(updated.getFat());
                    return ResponseEntity.ok(repository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE
    @Operation(summary = "Izbriše recept (samo avtor)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        Long userId = currentUserId(authentication);
        return repository.findById(id)
                .map(existing -> {
                    requireOwner(existing, userId);
                    repository.delete(existing);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
