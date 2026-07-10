package org.example;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Getter
@Setter


public class CoreStore {

    private final ConcurrentHashMap<String, StoreEntry> store = new ConcurrentHashMap<>();
    private EvictionManager evictionManager;
    private PersistenceController persistenceController;
    private MetricsService metricsService;


    public CoreStore(EvictionManager evictionManager, PersistenceController persistenceController,
                     MetricsService metricsService) {
        this.evictionManager = evictionManager;
        this.persistenceController = persistenceController;
        this.metricsService = metricsService;
    }


    public void set(String key, Object value, DataType type, Instant ttl) {
        StoreEntry entry = new StoreEntry(value, type, ttl, Instant.now());
        store.put(key, entry);
        evictionManager.checkAndEvict();
        persistenceController.save();
        metricsService.recordRequest();
    }

    public StoreEntry get(String key) {
        StoreEntry entry = store.get(key);

        if (entry == null) {
            metricsService.recordRequest();
            return null;
        }

        if (entry.isExpired()) {
            store.remove(key);
            metricsService.recordExpiry();
            return null;
        }

        entry.setLastAccessed(Instant.now());
        metricsService.recordRequest();
        return entry;
    }

    public void delete(String key) {
        if (store.containsKey(key)) {
           store.remove(key);
           metricsService.recordRequest();
        } else {
            System.out.println("Key doesn't exist");
        }

    }

    public boolean exists(String key) {
        return store.containsKey(key);
    }

}
