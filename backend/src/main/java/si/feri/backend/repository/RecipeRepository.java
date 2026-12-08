
package si.feri.backend.repository;

import si.feri.backend.Recipe;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    // Iskanje receptov po naslovu ali sestavinah
    Page<Recipe> findByTitleContainingIgnoreCaseOrIngredientsContainingIgnoreCase(
            String title, String ingredients, Pageable pageable);

    //  Pridobivanje receptov, ki jih je objavil določen uporabnik
    List<Recipe> findByOwnerId(Long ownerId);
}
