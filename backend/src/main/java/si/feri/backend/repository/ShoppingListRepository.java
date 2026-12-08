package si.feri.backend.repository;

import si.feri.backend.ShoppingList;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShoppingListRepository extends JpaRepository<ShoppingList, Long> {
    @EntityGraph(attributePaths = "items")
    List<ShoppingList> findAllByOwner_IdOrderByIdDesc(Long ownerId);
}
