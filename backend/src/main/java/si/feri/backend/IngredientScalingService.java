
package si.feri.backend;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class IngredientScalingService {

    // Preracunavanje kolicine sestavine glede na stevilo porcij
    public BigDecimal scaleQuantity(
            BigDecimal originalQuantity,
            int originalServings,
            int newServings) {

        // Preverjanje veljavnosti kolicine
        if (originalQuantity == null ||
                originalQuantity.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Kolicina sestavine ne sme biti negativna ali null."
            );
        }

        // Preverjanje stevila porcij
        if (originalServings <= 0 || newServings <= 0) {

            throw new IllegalArgumentException(
                    "Stevilo porcij mora biti vecje od 0."
            );
        }

        // Nova kolicina = osnovna kolicina * nove porcije / osnovne porcije
        return originalQuantity
                .multiply(BigDecimal.valueOf(newServings))
                .divide(
                        BigDecimal.valueOf(originalServings),
                        2,
                        RoundingMode.HALF_UP
                );
    }
}
