
package si.feri.backend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class IngredientScalingServiceTest {

    private IngredientScalingService scalingService;

    @BeforeEach
    void setUp() {
        scalingService = new IngredientScalingService();
    }

    // TEST 1: Povecanje stevila porcij
    @Test
    void shouldIncreaseQuantity() {

        BigDecimal result = scalingService.scaleQuantity(
                new BigDecimal("200"),
                2,
                4
        );

        assertEquals(new BigDecimal("400.00"), result);
    }

    // TEST 2: Zmanjsanje stevila porcij
    @Test
    void shouldDecreaseQuantity() {

        BigDecimal result = scalingService.scaleQuantity(
                new BigDecimal("400"),
                4,
                2
        );

        assertEquals(new BigDecimal("200.00"), result);
    }

    // TEST 3: Enako stevilo porcij
    @Test
    void shouldKeepOriginalQuantity() {

        BigDecimal result = scalingService.scaleQuantity(
                new BigDecimal("150"),
                3,
                3
        );

        assertEquals(new BigDecimal("150.00"), result);
    }

    // TEST 4: Pravilno zaokrozevanje decimalnih vrednosti
    @Test
    void shouldRoundDecimalQuantity() {

        BigDecimal result = scalingService.scaleQuantity(
                new BigDecimal("1"),
                8,
                1
        );

        assertEquals(new BigDecimal("0.13"), result);
    }

    // TEST 5: Nicelna kolicina sestavine je dovoljena
    @Test
    void shouldAllowZeroQuantity() {

        BigDecimal result = scalingService.scaleQuantity(
                BigDecimal.ZERO,
                2,
                4
        );

        assertEquals(new BigDecimal("0.00"), result);
    }

    // TEST 6: Osnovno stevilo porcij ne sme biti 0
    @Test
    void shouldRejectZeroOriginalServings() {

        assertThrows(IllegalArgumentException.class, () ->
                scalingService.scaleQuantity(
                        new BigDecimal("200"),
                        0,
                        4
                )
        );
    }

    // TEST 7: Novo stevilo porcij ne sme biti 0
    @Test
    void shouldRejectZeroNewServings() {

        assertThrows(IllegalArgumentException.class, () ->
                scalingService.scaleQuantity(
                        new BigDecimal("200"),
                        2,
                        0
                )
        );
    }

    // TEST 8: Negativno stevilo porcij ni dovoljeno
    @Test
    void shouldRejectNegativeServings() {

        assertThrows(IllegalArgumentException.class, () ->
                scalingService.scaleQuantity(
                        new BigDecimal("200"),
                        2,
                        -3
                )
        );
    }

    // TEST 9: Kolicina null ni dovoljena
    @Test
    void shouldRejectNullQuantity() {

        assertThrows(IllegalArgumentException.class, () ->
                scalingService.scaleQuantity(
                        null,
                        2,
                        4
                )
        );
    }

    // TEST 10: Negativna kolicina ni dovoljena
    @Test
    void shouldRejectNegativeQuantity() {

        assertThrows(IllegalArgumentException.class, () ->
                scalingService.scaleQuantity(
                        new BigDecimal("-100"),
                        2,
                        4
                )
        );
    }
}
