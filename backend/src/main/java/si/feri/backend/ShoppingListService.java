package si.feri.backend;

import si.feri.backend.repository.ShoppingListRepository;
import si.feri.backend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

import static si.feri.backend.controller.ShoppingListController.ItemResponse;
import static si.feri.backend.controller.ShoppingListController.ShoppingListResponse;

@Service
@Transactional
public class ShoppingListService {
    private final ShoppingListRepository lists;
    private final UserRepository users;

    public ShoppingListService(ShoppingListRepository lists, UserRepository users) {
        this.lists = lists;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public ShoppingListResponse get(Long id, Authentication auth) {
        return ShoppingListResponse.from(ownedList(id, auth));
    }

    public ShoppingListResponse update(Long id, String name, LocalDate date, Authentication auth) {
        ShoppingList list = ownedList(id, auth);
        list.update(requiredText(name, 100, "Naslov seznama"), date);
        return ShoppingListResponse.from(list);
    }

    public ItemResponse addItem(Long id, String name, String quantity, Authentication auth) {
        ShoppingList list = ownedList(id, auth);
        ShoppingListItem item = list.addItem(requiredText(name, 100, "Ime sestavine"), quantity(quantity));
        lists.saveAndFlush(list);
        return response(item);
    }

    public ItemResponse updateItem(Long id, Long itemId, String name, String quantity, Authentication auth) {
        ShoppingListItem item = findItem(ownedList(id, auth), itemId);
        item.update(requiredText(name, 100, "Ime sestavine"), quantity(quantity));
        return response(item);
    }

    public void deleteItem(Long id, Long itemId, Authentication auth) {
        ShoppingList list = ownedList(id, auth);
        list.removeItem(findItem(list, itemId));
    }

    private ShoppingList ownedList(Long id, Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        AppUser user = users.findByUsername(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        ShoppingList list = lists.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seznam ne obstaja."));
        if (!list.getOwner().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Urejaš lahko samo svoje sezname.");
        }
        return list;
    }

    private ShoppingListItem findItem(ShoppingList list, Long itemId) {
        return list.getItems().stream().filter(item -> itemId.equals(item.getId())).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sestavina ne obstaja."));
    }

    private String requiredText(String value, int max, String label) {
        String text = value == null ? "" : value.strip();
        if (text.isEmpty() || text.length() > max || text.indexOf(0) >= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    label + " mora vsebovati od 1 do " + max + " znakov.");
        }
        return text;
    }

    private String quantity(String value) {
        String text = value == null ? "" : value.strip();
        if (text.length() > 50 || text.indexOf(0) >= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Količina ima lahko največ 50 znakov.");
        }
        return text;
    }

    private ItemResponse response(ShoppingListItem item) {
        return new ItemResponse(item.getId(), item.getName(), item.getQuantity());
    }
}
