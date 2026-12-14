
package si.feri.backend;

import si.feri.backend.controller.RecipeController;
import si.feri.backend.repository.RecipeRepository;
import si.feri.backend.repository.UserRepository;
import si.feri.backend.repository.RatingRepository;

import jakarta.persistence.EntityManager;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecipeNutritionUnitTest {

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private RecipeController recipeController;


    // TEST 1: Preveri uspešno ustvarjanje recepta
    // z veljavnimi hranilnimi vrednostmi.
    @Test
    void shouldCreateRecipeWithValidNutrition() {

        Recipe recipe = new Recipe();

        recipe.setCalories(new BigDecimal("450"));
        recipe.setProtein(new BigDecimal("25"));
        recipe.setCarbohydrates(new BigDecimal("50"));
        recipe.setFat(new BigDecimal("15"));

        Authentication authentication = mock(Authentication.class);
        AppUser user = mock(AppUser.class);

        when(authentication.getName()).thenReturn("testuser");

        when(userRepository.findByUsername("testuser"))
                .thenReturn(Optional.of(user));

        when(user.getId()).thenReturn(5L);

        when(recipeRepository.save(recipe))
                .thenReturn(recipe);

        Recipe result = recipeController.create(
                recipe, authentication
        );

        assertEquals(new BigDecimal("450"), result.getCalories());
        assertEquals(new BigDecimal("25"), result.getProtein());
        assertEquals(new BigDecimal("50"), result.getCarbohydrates());
        assertEquals(new BigDecimal("15"), result.getFat());

        verify(recipeRepository).save(recipe);

        assertEquals(5L, result.getOwnerId());
    }


    // TEST 2: Preveri zavrnitev negativnih kalorij.
    @Test
    void shouldRejectNegativeCalories() {

        Recipe recipe = new Recipe();
        recipe.setCalories(new BigDecimal("-100"));

        Authentication authentication = mock(Authentication.class);
        AppUser user = mock(AppUser.class);

        when(authentication.getName()).thenReturn("testuser");

        when(userRepository.findByUsername("testuser"))
                .thenReturn(Optional.of(user));

        when(user.getId()).thenReturn(5L);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> recipeController.create(recipe, authentication)
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(recipeRepository, never())
                .save(any(Recipe.class));
    }


    // TEST 3: Preveri, da so vrednosti 0 dovoljene.
    @Test
    void shouldAllowZeroNutritionValues() {

        Recipe recipe = new Recipe();

        recipe.setCalories(BigDecimal.ZERO);
        recipe.setProtein(BigDecimal.ZERO);
        recipe.setCarbohydrates(BigDecimal.ZERO);
        recipe.setFat(BigDecimal.ZERO);

        Authentication authentication = mock(Authentication.class);
        AppUser user = mock(AppUser.class);

        when(authentication.getName()).thenReturn("testuser");

        when(userRepository.findByUsername("testuser"))
                .thenReturn(Optional.of(user));

        when(user.getId()).thenReturn(5L);

        when(recipeRepository.save(recipe))
                .thenReturn(recipe);

        Recipe result = recipeController.create(
                recipe, authentication
        );

        assertEquals(BigDecimal.ZERO, result.getCalories());
        assertEquals(BigDecimal.ZERO, result.getProtein());
        assertEquals(BigDecimal.ZERO, result.getCarbohydrates());
        assertEquals(BigDecimal.ZERO, result.getFat());

        verify(recipeRepository).save(recipe);
    }


    // TEST 4: Preveri ustvarjanje recepta
    // brez hranilnih podatkov.
    @Test
    void shouldCreateRecipeWithoutNutrition() {

        Recipe recipe = new Recipe();

        Authentication authentication = mock(Authentication.class);
        AppUser user = mock(AppUser.class);

        when(authentication.getName()).thenReturn("testuser");

        when(userRepository.findByUsername("testuser"))
                .thenReturn(Optional.of(user));

        when(user.getId()).thenReturn(5L);

        when(recipeRepository.save(recipe))
                .thenReturn(recipe);

        Recipe result = recipeController.create(
                recipe, authentication
        );

        assertNull(result.getCalories());
        assertNull(result.getProtein());
        assertNull(result.getCarbohydrates());
        assertNull(result.getFat());

        verify(recipeRepository).save(recipe);

        assertEquals(5L, result.getOwnerId());
    }


    // TEST 5: Preveri uspešno posodabljanje
    // hranilnih vrednosti obstoječega recepta.
    @Test
    void shouldUpdateRecipeNutrition() {

        Recipe existing = new Recipe();
        existing.setId(10L);
        existing.setOwnerId(5L);
        existing.setCalories(new BigDecimal("200"));
        existing.setProtein(new BigDecimal("10"));
        existing.setCarbohydrates(new BigDecimal("30"));
        existing.setFat(new BigDecimal("5"));

        Recipe updated = new Recipe();
        updated.setCalories(new BigDecimal("450"));
        updated.setProtein(new BigDecimal("25"));
        updated.setCarbohydrates(new BigDecimal("50"));
        updated.setFat(new BigDecimal("15"));

        Authentication authentication = mock(Authentication.class);
        AppUser user = mock(AppUser.class);

        when(authentication.getName()).thenReturn("testuser");

        when(userRepository.findByUsername("testuser"))
                .thenReturn(Optional.of(user));

        when(user.getId()).thenReturn(5L);

        when(recipeRepository.findById(10L))
                .thenReturn(Optional.of(existing));

        when(recipeRepository.save(existing))
                .thenReturn(existing);

        ResponseEntity<Recipe> response = recipeController.update(
                10L, updated, authentication
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());

        Recipe result = response.getBody();

        assertNotNull(result);

        assertEquals(new BigDecimal("450"), result.getCalories());
        assertEquals(new BigDecimal("25"), result.getProtein());
        assertEquals(new BigDecimal("50"), result.getCarbohydrates());
        assertEquals(new BigDecimal("15"), result.getFat());

        verify(recipeRepository).save(existing);
    }
}
