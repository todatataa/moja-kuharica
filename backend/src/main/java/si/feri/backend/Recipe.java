package si.feri.backend;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import org.hibernate.annotations.Formula;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonSetter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

@Entity //klasa recipe je tabela u bazi
public class Recipe {

    @Id //primarni kljuc koji baza sama povecava
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 2000)
    private String description;

    @Column(length = 4000)
    private String ingredients;

    @Column(length = 4000)
    private String instructions;

    private Integer baseServings;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "recipe_ingredients", joinColumns = @JoinColumn(name = "recipe_id"))
    @OrderColumn(name = "position_index")
    @Fetch(FetchMode.SUBSELECT)
    private List<RecipeIngredient> ingredientDetails = new ArrayList<>();

    private int preparationTimeMinutes;

    // Hranilne vrednosti na eno porcijo
    @Column(precision = 10, scale = 2)
    private BigDecimal calories;

    @Column(precision = 10, scale = 2)
    private BigDecimal protein;

    @Column(precision = 10, scale = 2)
    private BigDecimal carbohydrates;

    @Column(precision = 10, scale = 2)
    private BigDecimal fat;

    // Id avtorja recepta. Stari recepti iz časa pred prijavo ga nimajo (null).
    private Long ownerId;

    @Formula("(select round(avg(r.score), 1) from recipe_ratings r where r.recipe_id = id)")
    private BigDecimal averageRating;

    @Formula("(select count(*) from recipe_ratings r where r.recipe_id = id)")
    private long ratingCount;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public BigDecimal getAverageRating() { return averageRating; }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public long getRatingCount() { return ratingCount; }

    public Recipe() {}

    public Integer getBaseServings() { return baseServings; }

    // Decimalnega vnosa ne smemo tiho zaokrožiti na celo število.
    @JsonSetter("baseServings")
    public void readBaseServings(BigDecimal value) {
        baseServings = value == null ? null : value.intValueExact();
    }

    public List<RecipeIngredient> getIngredientDetails() { return ingredientDetails; }

    public void setIngredientDetails(List<RecipeIngredient> items) {
        ingredientDetails.clear();
        if (items != null) ingredientDetails.addAll(items);
    }

    public void copyPortionsFrom(Recipe source) {
        baseServings = source.baseServings;
        setIngredientDetails(source.ingredientDetails);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIngredients() { return ingredients; }
    public void setIngredients(String ingredients) { this.ingredients = ingredients; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public int getPreparationTimeMinutes() { return preparationTimeMinutes; }
    public void setPreparationTimeMinutes(int preparationTimeMinutes) { this.preparationTimeMinutes = preparationTimeMinutes; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public BigDecimal getCalories() {
        return calories;
    }

    public void setCalories(BigDecimal calories) {
        this.calories = calories;
    }

    public BigDecimal getProtein() {
        return protein;
    }

    public void setProtein(BigDecimal protein) {
        this.protein = protein;
    }

    public BigDecimal getCarbohydrates() {
        return carbohydrates;
    }

    public void setCarbohydrates(BigDecimal carbohydrates) {
        this.carbohydrates = carbohydrates;
    }

    public BigDecimal getFat() {
        return fat;
    }

    public void setFat(BigDecimal fat) {
        this.fat = fat;
    }
}
