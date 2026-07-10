import org.example.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CoreStoreTest {

    @Mock
    private EvictionManager evictionManager;

    @Mock
    private PersistenceController persistenceController;

    @Mock
    private MetricsService metricsService;

    @Mock
    private TtlManager ttlManager;


    private CoreStore coreStore;

    @BeforeEach
    void setUp() {
        coreStore = new CoreStore(evictionManager, persistenceController, metricsService);
    }

    @Test
    void settingAKeyShouldTriggerEvictionCheck() {
        coreStore.set("username", "Alice", DataType.STRING, null);

        verify(evictionManager, times(1)).checkAndEvict();
    }

    @Test
    void settingAKeyAndGettingItShouldReturnTheValue() {
        coreStore.set("username", "Alice", DataType.STRING, null);

        StoreEntry result = coreStore.get("username");

        assertEquals("Alice", result.getValue());
    }

    @Test
    void getAKeyThatDoesNotExists() {

        assertFalse(coreStore.exists("username"));
    }

    @Test
    void getAKeyThatIsExpired() {
        coreStore.set("username", "Alice", DataType.STRING, Instant.now().minusSeconds(30));
        StoreEntry result = coreStore.get("username");

        verify(metricsService, times(1)).recordExpiry();
        assertNull(result);
    }
}