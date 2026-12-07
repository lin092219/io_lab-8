package put.io.testing;

public class PricingService {
    private final PriceCatalog catalog;
    private final AudiobookPriceCalculator calculator;

    public PricingService(PriceCatalog catalog, AudiobookPriceCalculator calculator) {
        this.catalog = catalog;
        this.calculator = calculator;
    }

    /**
     * Fetches and validates the base price, even for subscribers.
     * Exceptions from the catalog propagate unchanged.
     */
    public long quote(String audiobookId, LoyaltyLevel level, boolean subscriber) {
        return calculator.calculate(catalog.findPrice(audiobookId), level, subscriber);
    }
}
