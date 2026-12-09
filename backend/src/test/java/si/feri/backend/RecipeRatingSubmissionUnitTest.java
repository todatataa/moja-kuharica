package si.feri.backend;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;
import si.feri.backend.controller.RecipeController;
import si.feri.backend.repository.RatingRepository;
import si.feri.backend.repository.RecipeRepository;
import si.feri.backend.repository.UserRepository;
import tools.jackson.databind.node.JsonNodeFactory;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class RecipeRatingSubmissionUnitTest {

    private static final long RECIPE_ID = 10L;
    private static final long USER_ID = 5L;

    private final RatingRepository ratings = mock(RatingRepository.class);
    private final EntityManager entityManager = mock(EntityManager.class);
    private final Recipe recipe = new Recipe();
    private final Authentication authentication =
            UsernamePasswordAuthenticationToken.authenticated("ivan", null, List.of());
    private RecipeController controller;

    @BeforeEach
    void setUp() {
        RecipeRepository recipes = mock(RecipeRepository.class);
        UserRepository users = mock(UserRepository.class);
        AppUser user = mock(AppUser.class);
        when(user.getId()).thenReturn(USER_ID);
        when(users.findByUsername(authentication.getName())).thenReturn(Optional.of(user));
        recipe.setOwnerId(6L);
        when(recipes.findById(RECIPE_ID)).thenReturn(Optional.of(recipe));
        controller = new RecipeController(recipes, users, ratings, entityManager);
    }

    // Po uspešnem vnosu ocene 4 kontroler osveži in vrne ocenjeni recept.
    @Test
    void acceptsRatingOfFour() {
        when(ratings.insertRating(RECIPE_ID, USER_ID, 4)).thenReturn(1);

        Recipe result = submitRating(4);

        verify(ratings).insertRating(RECIPE_ID, USER_ID, 4);
        verify(entityManager).refresh(recipe);
        assertSame(recipe, result);
    }

    // Ocena pod dovoljeno mejo se zavrne pred poskusom vnosa.
    @Test
    void rejectsRatingOfZero() {
        ResponseStatusException failure = assertThrows(ResponseStatusException.class,
                () -> submitRating(0));

        assertEquals(HttpStatus.BAD_REQUEST, failure.getStatusCode());
        verifyNoInteractions(ratings, entityManager);
    }

    // Ocena nad dovoljeno mejo se zavrne pred poskusom vnosa.
    @Test
    void rejectsRatingOfSix() {
        ResponseStatusException failure = assertThrows(ResponseStatusException.class,
                () -> submitRating(6));

        assertEquals(HttpStatus.BAD_REQUEST, failure.getStatusCode());
        verifyNoInteractions(ratings, entityManager);
    }

    // Repozitorij pri ponovnem ocenjevanju vrne 0 vstavljenih vrstic.
    @Test
    void rejectsSecondRatingFromSameUser() {
        when(ratings.insertRating(RECIPE_ID, USER_ID, 4)).thenReturn(1);
        when(ratings.insertRating(RECIPE_ID, USER_ID, 5)).thenReturn(0);
        submitRating(4);

        ResponseStatusException failure = assertThrows(ResponseStatusException.class,
                () -> submitRating(5));

        assertEquals(HttpStatus.CONFLICT, failure.getStatusCode());
        verify(ratings).insertRating(RECIPE_ID, USER_ID, 4);
        verify(ratings).insertRating(RECIPE_ID, USER_ID, 5);
        verify(entityManager).refresh(recipe);
        verifyNoMoreInteractions(ratings, entityManager);
    }

    private Recipe submitRating(int value) {
        return controller.rate(RECIPE_ID,
                JsonNodeFactory.instance.objectNode().put("value", value), authentication);
    }
}
