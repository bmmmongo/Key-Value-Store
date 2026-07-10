import org.example.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class TtlManagerTest {

    @Mock
    private EvictionManager evictionManager;

    @Mock
    private PersistenceController persistenceController;

    @Mock
    private MetricsService metricsService;


    private CoreStore coreStore;
    private TtlManager ttlManager;

    @BeforeEach
    void setUp() {
        coreStore = new CoreStore(evictionManager, persistenceController, metricsService);
        ttlManager = new TtlManager(coreStore, 10);
    }

    @Test
    void removeExpiredKeysRemovesOnlyExpiredKeys() {
        coreStore.set("expired","Ben", DataType.STRING, Instant.now().minusSeconds(30));
        coreStore.set("forever", "Alice", DataType.STRING, null);
        coreStore.set("valid", "Charlie", DataType.STRING, Instant.now().plusSeconds(120));

        ttlManager.removeExpiredKeys();

        assertFalse(coreStore.exists("expired"));
        assertTrue(coreStore.exists("valid"));
        assertTrue(coreStore.exists("forever"));

    }
}
