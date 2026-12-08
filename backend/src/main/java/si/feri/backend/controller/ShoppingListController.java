package si.feri.backend.controller;

import si.feri.backend.AppUser;
import si.feri.backend.ShoppingList;
import si.feri.backend.repository.ShoppingListRepository;
import si.feri.backend.ShoppingListService;
import si.feri.backend.repository.UserRepository;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/shopping-lists")
public class ShoppingListController {
    private final ShoppingListRepository lists;
    private final UserRepository users;
    private final ShoppingListService service;

    public ShoppingListController(ShoppingListRepository lists, UserRepository users, ShoppingListService service) {
        this.lists = lists;
        this.users = users;
        this.service = service;
    }

    @Operation(summary = "Vrne nakupovalne sezname prijavljenega uporabnika")
    @GetMapping
    @Transactional(readOnly = true)
    public List<ShoppingListResponse> list(Authentication authentication) {
        return lists.findAllByOwner_IdOrderByIdDesc(currentUser(authentication).getId())
                .stream().map(ShoppingListResponse::from).toList();
    }

    @Operation(summary = "Ustvari nakupovalni seznam z datumom in postavkami")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public ShoppingListResponse create(@RequestBody CreateRequest request, Authentication authentication) {
        String name = validText(request.name(), 100, "Naslov seznama");
        if (request.shoppingDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Izberi datum nakupa.");
        }

        ShoppingList list = new ShoppingList(name, request.shoppingDate(), currentUser(authentication));
        if (request.items() != null) {
            for (ItemRequest item : request.items()) {
                if (item == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vnesi sestavino in količino.");
                }
                list.addItem(validText(item.name(), 100, "Ime sestavine"),
                        validText(item.quantity(), 50, "Količina"));
            }
        }

        return ShoppingListResponse.from(lists.save(list));
    }

    @Operation(summary = "Vrne podrobnosti lastnega nakupovalnega seznama")
    @GetMapping("/{id}")
    public ShoppingListResponse get(@PathVariable Long id, Authentication auth) {
        return service.get(id, auth);
    }

    @Operation(summary = "Posodobi ime in datum lastnega nakupovalnega seznama")
    @PutMapping("/{id}")
    public ShoppingListResponse update(@PathVariable Long id, @RequestBody UpdateRequest request, Authentication auth) {
        return service.update(id, request.name(), request.shoppingDate(), auth);
    }

    @Operation(summary = "Doda sestavino na nakupovalni seznam")
    @PostMapping("/{id}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse addItem(@PathVariable Long id, @RequestBody ItemRequest request, Authentication auth) {
        return service.addItem(id, request.name(), request.quantity(), auth);
    }

    @Operation(summary = "Posodobi sestavino na nakupovalnem seznamu")
    @PutMapping("/{id}/items/{itemId}")
    public ItemResponse updateItem(@PathVariable Long id, @PathVariable Long itemId,
                                   @RequestBody ItemRequest request, Authentication auth) {
        return service.updateItem(id, itemId, request.name(), request.quantity(), auth);
    }

    @Operation(summary = "Odstrani sestavino z nakupovalnega seznama")
    @DeleteMapping("/{id}/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(@PathVariable Long id, @PathVariable Long itemId, Authentication auth) {
        service.deleteItem(id, itemId, auth);
    }

    private AppUser currentUser(Authentication authentication) {
        return users.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Uporabnik ne obstaja več."));
    }

    private String validText(String value, int maxLength, String label) {
        String text = value == null ? "" : value.strip();
        if (text.isEmpty() || text.length() > maxLength || text.indexOf(0) >= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    label + " mora vsebovati od 1 do " + maxLength + " znakov.");
        }
        return text;
    }

    public record CreateRequest(String name, LocalDate shoppingDate, List<ItemRequest> items) {}
    public record UpdateRequest(String name, LocalDate shoppingDate) {}
    public record ItemRequest(String name, String quantity) {}
    public record ItemResponse(Long id, String name, String quantity) {}

    public record ShoppingListResponse(Long id, String name, LocalDate shoppingDate,
                                       List<ItemResponse> items) {
        public static ShoppingListResponse from(ShoppingList list) {
            return new ShoppingListResponse(list.getId(), list.getName(), list.getShoppingDate(),
                    list.getItems().stream()
                            .map(item -> new ItemResponse(item.getId(), item.getName(), item.getQuantity()))
                            .toList());
        }
    }
}
