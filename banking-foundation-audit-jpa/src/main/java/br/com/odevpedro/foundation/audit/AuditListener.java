package br.com.odevpedro.foundation.audit;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import java.time.LocalDateTime;

public class AuditListener {

    @PrePersist
    public void prePersist(Object entity) {
        if (entity instanceof AuditEntity audit) {
            LocalDateTime now = LocalDateTime.now();
            audit.setCreatedAt(now);
            audit.setUpdatedAt(now);
        }
    }

    @PreUpdate
    public void preUpdate(Object entity) {
        if (entity instanceof AuditEntity audit) {
            audit.setUpdatedAt(LocalDateTime.now());
        }
    }
}
