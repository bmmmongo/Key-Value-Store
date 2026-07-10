import org.example.DataType;
import org.example.StoreEntry;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Instant;

public class StoreEntryTest {

    @Test
    void keyWithNoTtlShouldNeverExpire() {
        // create a StoreEntry with ttlExpiresAt = null
        StoreEntry storeEntry = new StoreEntry("Test", DataType.STRING, null, Instant.now());
        // call isExpired()
        boolean result = storeEntry.isExpired();
        // assert it returns false
        Assertions.assertFalse(result);
    }

    @Test
    void keyWithFutureTtlShouldNotBeExpired() {
        // create a StoreEntry with ttlExpiresAt = Instant.now().plusSeconds(30)
        StoreEntry storeEntry = new StoreEntry("Test", DataType.STRING, Instant.now().plusSeconds(30), Instant.now());
        // call isExpired()
        boolean result = storeEntry.isExpired();
        // assert it returns false
        Assertions.assertFalse(result);
    }

    @Test
    void keyWithPastTtlShouldBeExpired() {
        // create a StoreEntry with ttlExpiresAt = Instant.now().minusSeconds(30)
        StoreEntry storeEntry = new StoreEntry("Test", DataType.STRING, Instant.now().minusSeconds(30), Instant.now());
        // call isExpired()
        boolean result = storeEntry.isExpired();
        // assert it returns true
        Assertions.assertTrue(result);
    }
}
