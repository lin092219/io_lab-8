package put.io.testing;

/** External catalog boundary. No network implementation is needed in this lab. */
public interface PriceCatalog {
    long findPrice(String audiobookId);
}
