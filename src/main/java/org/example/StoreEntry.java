package org.example;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
@Getter
@Setter

public class StoreEntry {
    private Object value;
    private DataType type;
    private Instant ttlExpiresAt;
    private Instant lastAccessed;

    public StoreEntry(Object value, DataType type,  Instant ttlExpiresAt, Instant lastAccessed){
        this.value = value;
        this.type = type;
        this.ttlExpiresAt = ttlExpiresAt;
        this.lastAccessed = lastAccessed;
    }

    public boolean isExpired() {
        if (this.ttlExpiresAt == null) {
            return false;
        } else return Instant.now().isAfter(this.ttlExpiresAt);
    }
}
