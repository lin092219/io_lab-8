package put.io.testing;

public class AudiobookPriceCalculator {
    public long calculate(long basePrice, LoyaltyLevel level, boolean subscriber) {
        if (basePrice < 0 || basePrice > 1_000_000) {
            throw new IllegalArgumentException("Price must be between 0 and 1000000 grosz");
        }
        if (subscriber) {
            return 0;
        }
        int percent = switch (level) {
            case STANDARD -> 100;
            case SILVER -> 90;
            case GOLD -> 80;
        };
        long price = basePrice * percent / 100;
        if (basePrice >= 5_000) {
            price -= 500;
        }
        return Math.max(0, price);
    }
}
