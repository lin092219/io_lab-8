package put.io.testing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PricingServiceTest {

    @Test
    void quoteReturnsPriceFromCatalogDiscountedForSilverCustomer() {
        var catalog = mock(PriceCatalog.class);
        when(catalog.findPrice("book-42")).thenReturn(6000L);
        var service = new PricingService(catalog, new AudiobookPriceCalculator());

        long actual = service.quote("book-42", LoyaltyLevel.SILVER, false);

        assertEquals(4900, actual);
        verify(catalog).findPrice("book-42");
    }

    @Test
    void invalidCatalogPriceIsRejectedEvenForSubscriber() {
        var catalog = mock(PriceCatalog.class);
        when(catalog.findPrice("book-42")).thenReturn(-1L);
        var service = new PricingService(catalog, new AudiobookPriceCalculator());

        assertThrows(IllegalArgumentException.class,
                () -> service.quote("book-42", LoyaltyLevel.STANDARD, true));
        verify(catalog).findPrice("book-42");
    }

    @Test
    void catalogFailureIsPropagatedUnchanged() {
        var catalog = mock(PriceCatalog.class);
        var failure = new IllegalStateException("Katalog niedostępny");
        when(catalog.findPrice("book-42")).thenThrow(failure);
        var service = new PricingService(catalog, new AudiobookPriceCalculator());

        var thrown = assertThrows(IllegalStateException.class,
                () -> service.quote("book-42", LoyaltyLevel.STANDARD, false));

        assertSame(failure, thrown);
    }
}
