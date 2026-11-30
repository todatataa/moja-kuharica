package si.feri.backend;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shopping_lists")
public class ShoppingList {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private LocalDate shoppingDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private AppUser owner;

    @OneToMany(mappedBy = "shoppingList", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ShoppingListItem> items = new ArrayList<>();

    protected ShoppingList() {}

    public ShoppingList(String name, LocalDate shoppingDate, AppUser owner) {
        this.name = name;
        this.shoppingDate = shoppingDate;
        this.owner = owner;
    }

    public ShoppingListItem addItem(String name, String quantity) {
        ShoppingListItem item = new ShoppingListItem(this, name, quantity);
        items.add(item);
        return item;
    }

    public void update(String name, LocalDate shoppingDate) {
        this.name = name;
        if (shoppingDate != null) this.shoppingDate = shoppingDate;
    }

    public void removeItem(ShoppingListItem item) { items.remove(item); }

    public Long getId() { return id; }
    public String getName() { return name; }
    public LocalDate getShoppingDate() { return shoppingDate; }
    public AppUser getOwner() { return owner; }
    public List<ShoppingListItem> getItems() { return items; }
}
