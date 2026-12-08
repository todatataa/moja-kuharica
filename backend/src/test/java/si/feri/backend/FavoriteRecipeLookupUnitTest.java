package si.feri.backend;

import si.feri.backend.controller.FavoriteRecipeController;
import si.feri.backend.repository.FavoriteRecipeRepository;
import si.feri.backend.repository.RecipeRepository;
import si.feri.backend.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class FavoriteRecipeLookupUnitTest {

    private static final long USER_ID = 5L;
    private final FavoriteRecipeRepository favorites = mock(FavoriteRecipeRepository.class);
    private final AppUser user = mock(AppUser.class);
    private final Authentication authentication =
            UsernamePasswordAuthenticationToken.authenticated("branka", null, List.of());
    private FavoriteRecipeController controller;

    @BeforeEach
    void setUp() {
        UserRepository users = mock(UserRepository.class);
        when(user.getId()).thenReturn(USER_ID);
        when(users.findByUsername("branka")).thenReturn(Optional.of(user));
        FavoriteRecipeService service = new FavoriteRecipeService(favorites, mock(RecipeRepository.class));
        controller = new FavoriteRecipeController(service, users);
    }

    // Repozitorij ima priljubljene recepte za dva uporabnika, zahteva pa pripada samo prvemu.
    @Test
    void returnsOnlyFavoritesOfTheAuthenticatedUser() {
        Recipe ownRecipe = new Recipe();
        Recipe otherRecipe = new Recipe();
        AppUser otherUser = mock(AppUser.class);
        when(favorites.findAllByUser_Id(USER_ID)).thenReturn(List.of(new FavoriteRecipe(user, ownRecipe)));
        when(favorites.findAllByUser_Id(6L)).thenReturn(List.of(new FavoriteRecipe(otherUser, otherRecipe)));

        assertEquals(List.of(ownRecipe), controller.getFavorites(authentication));
        verify(favorites).findAllByUser_Id(USER_ID);
        verifyNoMoreInteractions(favorites);
    }

    // Prazen rezultat poizvedbe se vrne kot prazen seznam.
    @Test
    void returnsEmptyListWhenUserHasNoFavorites() {
        when(favorites.findAllByUser_Id(USER_ID)).thenReturn(List.of());

        assertEquals(List.of(), controller.getFavorites(authentication));
        verify(favorites).findAllByUser_Id(USER_ID);
    }
}
