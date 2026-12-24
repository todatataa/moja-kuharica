package si.feri.backend;

import si.feri.backend.repository.RatingRepository;
import si.feri.backend.controller.RecipeController;
import si.feri.backend.repository.RecipeRepository;
import si.feri.backend.repository.UserRepository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import tools.jackson.databind.node.JsonNodeFactory;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class RecipeRatingUnitTest {

    private static final long RECIPE_ID = 10L;
    private static final long USER_ID = 5L;
    private final RatingRepository ratings = mock(RatingRepository.class);
    private final EntityManager entityManager = mock(EntityManager.class);
    private final Recipe recipe = new Recipe();
    private final Authentication authentication =
            UsernamePasswordAuthenticationToken.authenticated("branka", null, List.of());
    private RecipeController controller;

    @BeforeEach
    void setUp() {
        RecipeRepository recipes = mock(RecipeRepository.class);
        UserRepository users = mock(UserRepository.class);
        AppUser user = mock(AppUser.class);
        when(user.getId()).thenReturn(USER_ID);
        when(users.findByUsername("branka")).thenReturn(Optional.of(user));
        recipe.setOwnerId(6L);
        when(recipes.findById(RECIPE_ID)).thenReturn(Optional.of(recipe));
        controller = new RecipeController(recipes, users, ratings, entityManager);
    }

    // test oznaci metodi
    //  @BeforeEach pred vsakim testom zažene metodo setUp()
    // Najnižja dovoljena ocena se posreduje repozitoriju brez spremembe.
    @Test
    void acceptsMinimumRating() {
        assertAcceptedRating(1);
    }

    // Najvišja dovoljena ocena je prav tako vključena v razpon.
    @Test
    void acceptsMaximumRating() {
        assertAcceptedRating(5);
    }

    private void assertAcceptedRating(int value) {
        when(ratings.insertRating(RECIPE_ID, USER_ID, value)).thenReturn(1);

        Recipe result = controller.rate(RECIPE_ID,
                JsonNodeFactory.instance.objectNode().put("value", value), authentication);

        verify(ratings).insertRating(RECIPE_ID, USER_ID, value);
        verify(entityManager).refresh(recipe);
        assertSame(recipe, result);
    }
}
