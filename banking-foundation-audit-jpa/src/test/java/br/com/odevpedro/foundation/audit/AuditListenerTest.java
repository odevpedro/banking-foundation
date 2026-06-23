package br.com.odevpedro.foundation.audit;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AuditListenerTest {

    private final AuditListener listener = new AuditListener();

    @Test
    void shouldSetCreatedAndUpdatedOnPersist() {
        var entity = new TestAuditEntity();
        entity.setId(1L);

        listener.prePersist(entity);

        assertNotNull(entity.getCreatedAt());
        assertNotNull(entity.getUpdatedAt());
        assertEquals(entity.getCreatedAt(), entity.getUpdatedAt());
    }

    @Test
    void shouldUpdateOnlyUpdatedOnUpdate() {
        var entity = new TestAuditEntity();
        entity.setId(1L);
        listener.prePersist(entity);

        LocalDateTime originalCreated = entity.getCreatedAt();

        listener.preUpdate(entity);

        assertEquals(originalCreated, entity.getCreatedAt());
        assertTrue(entity.getUpdatedAt().isAfter(originalCreated)
                || entity.getUpdatedAt().equals(originalCreated));
    }

    @Entity
    @Table(name = "test_audit")
    static class TestAuditEntity extends AuditEntity {
        @Id
        private Long id;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
}
