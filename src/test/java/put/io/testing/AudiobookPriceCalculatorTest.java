package put.io.testing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class AudiobookPriceCalculatorTest {

    @ParameterizedTest(name = "cena bazowa = {0}, oczekiwana = {1}")
    @CsvSource({
            "4999, 4499",
            "5000, 4000",
            "5001, 4000"
    })
    void silverCustomerPaysDiscountedPriceAndThresholdUsesBasePrice(long basePrice, long expected) {
        var calculator = new AudiobookPriceCalculator();
        long actual = calculator.calculate(basePrice, LoyaltyLevel.SILVER, false);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "cena bazowa = {0}, oczekiwana = {1}")
    @CsvSource({
            "4999, 3999",
            "5000, 3500",
            "5001, 3500"
    })
    void goldCustomerPaysDiscountedPriceAndThresholdUsesBasePrice(long basePrice, long expected) {
        var calculator = new AudiobookPriceCalculator();
        long actual = calculator.calculate(basePrice, LoyaltyLevel.GOLD, false);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "cena bazowa = {0}, oczekiwana = {1}")
    @CsvSource({
            "4999, 4999",
            "5000, 4500",
            "5001, 4501"
    })
    void standardCustomerPaysFullPriceMinusThresholdDiscount(long basePrice, long expected) {
        var calculator = new AudiobookPriceCalculator();
        long actual = calculator.calculate(basePrice, LoyaltyLevel.STANDARD, false);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "cena bazowa = {0}, poziom = {1}, oczekiwana = {2}")
    @CsvSource({
            "101, SILVER, 90",
            "101, GOLD, 80",
            "6000, SILVER, 4900",
            "6000, GOLD, 4300"
    })
    void percentageDiscountIsRoundedDownToWholeGrosz(long basePrice, LoyaltyLevel level, long expected) {
        var calculator = new AudiobookPriceCalculator();
        long actual = calculator.calculate(basePrice, level, false);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "cena bazowa = {0}, poziom = {1}")
    @CsvSource({
            "1000, STANDARD",
            "1000, SILVER",
            "1000, GOLD",
            "5000, GOLD"
    })
    void subscriberPaysNothingRegardlessOfLevel(long basePrice, LoyaltyLevel level) {
        var calculator = new AudiobookPriceCalculator();
        long actual = calculator.calculate(basePrice, level, true);
        assertEquals(0, actual);
    }

    @ParameterizedTest(name = "cena bazowa = {0}, oczekiwana = {1}")
    @CsvSource({
            "0, 0",
            "1000000, 999500"
    })
    void boundaryPricesAreAccepted(long basePrice, long expected) {
        var calculator = new AudiobookPriceCalculator();
        long actual = calculator.calculate(basePrice, LoyaltyLevel.STANDARD, false);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "cena bazowa = {0}, abonent = {1}")
    @CsvSource({
            "-1, false",
            "1000001, false",
            "-1, true",
            "1000001, true"
    })
    void priceOutsideAllowedRangeIsRejectedEvenForSubscriber(long basePrice, boolean subscriber) {
        var calculator = new AudiobookPriceCalculator();
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(basePrice, LoyaltyLevel.STANDARD, subscriber));
    }

    @Test
    void finalPriceIsNeverNegative() {
        var calculator = new AudiobookPriceCalculator();
        long actual = calculator.calculate(0, LoyaltyLevel.GOLD, false);
        assertTrue(actual >= 0);
    }
}
