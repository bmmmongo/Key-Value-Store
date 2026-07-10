package org.example;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TtlManager {
    private CoreStore coreStore;
    private ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(1);
    private long time;

    public TtlManager(CoreStore coreStore, long time) {
        this.coreStore = coreStore;
        this.time = time;
    };

    public void removeExpiredKeys() {
        for (Map.Entry<String, StoreEntry> entry : coreStore.getStore().entrySet()) {
            if (entry.getValue().isExpired()) {
                coreStore.delete(entry.getKey());
            }
        }
    }

     public void start() {
        scheduledExecutorService.scheduleAtFixedRate(this::removeExpiredKeys, time, time, TimeUnit.SECONDS);
     }
}