package si.feri.backend;

import jakarta.persistence.*;

@Entity
@Table(name = "shopping_list_items")
public class ShoppingListItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shopping_list_id", nullable = false)
    private ShoppingList shoppingList;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String quantity;

    protected ShoppingListItem() {}

    ShoppingListItem(ShoppingList shoppingList, String name, String quantity) {
        this.shoppingList = shoppingList;
        this.name = name;
        this.quantity = quantity;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getQuantity() { return quantity; }

    public void update(String name, String quantity) {
        this.name = name;
        this.quantity = quantity;
    }
}
