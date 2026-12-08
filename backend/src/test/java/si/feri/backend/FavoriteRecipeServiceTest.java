
package si.feri.backend;

import si.feri.backend.repository.FavoriteRecipeRepository;
import si.feri.backend.repository.RecipeRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavoriteRecipeServiceTest {

    @Mock
    private FavoriteRecipeRepository favoriteRepository;

    @Mock
    private RecipeRepository recipeRepository;

    @InjectMocks
    private FavoriteRecipeService favoriteService;

    // Preveri, da se recept uspešno doda med priljubljene.
    @Test
    void shouldAddRecipeToFavorites() {

        AppUser user = mock(AppUser.class);
        Recipe recipe = new Recipe();

        when(user.getId()).thenReturn(5L);

        when(recipeRepository.findById(10L))
                .thenReturn(Optional.of(recipe));

        when(favoriteRepository.existsByUser_IdAndRecipe_Id(5L, 10L))
                .thenReturn(false);

        favoriteService.addFavorite(user, 10L);

        verify(favoriteRepository).save(
                argThat(favorite ->
                        favorite.getUser() == user &&
                                favorite.getRecipe() == recipe)
        );
    }


    // Preveri, da se priljubljeni recept uspešno odstrani.
    @Test
    void shouldRemoveRecipeFromFavorites() {

        AppUser user = mock(AppUser.class);
        Recipe recipe = new Recipe();
        FavoriteRecipe favorite = new FavoriteRecipe(user, recipe);

        when(user.getId()).thenReturn(5L);

        when(recipeRepository.existsById(10L))
                .thenReturn(true);

        when(favoriteRepository.findByUser_IdAndRecipe_Id(5L, 10L))
                .thenReturn(Optional.of(favorite));

        favoriteService.removeFavorite(user, 10L);

        verify(favoriteRepository).delete(favorite);
    }


    // Preveri, da se isti recept ne doda dvakrat med priljubljene.
    @Test
    void shouldNotAddDuplicateFavorite() {

        AppUser user = mock(AppUser.class);
        Recipe recipe = new Recipe();

        when(user.getId()).thenReturn(5L);

        when(recipeRepository.findById(10L))
                .thenReturn(Optional.of(recipe));

        when(favoriteRepository.existsByUser_IdAndRecipe_Id(5L, 10L))
                .thenReturn(true);

        favoriteService.addFavorite(user, 10L);

        verify(favoriteRepository, never())
                .save(any(FavoriteRecipe.class));
    }

    // Preveri, da dodajanje neobstoječega recepta vrne napako 404.
    @Test
    void shouldRejectNonExistingRecipe() {

        AppUser user = mock(AppUser.class);

        when(recipeRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> favoriteService.addFavorite(user, 999L)
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verify(favoriteRepository, never())
                .save(any(FavoriteRecipe.class));
    }



}
