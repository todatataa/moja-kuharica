package si.feri.backend;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Embeddable
public record RecipeIngredient(
        @Column(nullable = false) String name,
        @Column(precision = 24, scale = 10) BigDecimal quantity,
        String unit) {

    public RecipeIngredient {
        name = name == null ? "" : name.trim();
        unit = unit == null ? "" : unit.trim();
    }

    public String asText() {
        String amount = quantity == null ? "" : quantity.stripTrailingZeros().toPlainString();
        return Stream.of(amount, unit, name).filter(s -> !s.isBlank()).collect(Collectors.joining(" "));
    }
}
