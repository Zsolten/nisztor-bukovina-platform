package com.bukovina.platform.support.notification.dao;

import com.bukovina.platform.support.notification.model.NotificationOutbox;
import jakarta.persistence.EntityManager;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class NotificationOutboxDao {

  private static final int BATCH_SIZE = 20;
  private static final long PROCESSING_TIMEOUT_MINUTES = 10;

  private final JdbcClient jdbcClient;
  private final EntityManager entityManager;

  public NotificationOutboxDao(JdbcClient jdbcClient, EntityManager entityManager) {
    this.jdbcClient = jdbcClient;
    this.entityManager = entityManager;
  }

  public Optional<NotificationOutbox> findById(UUID id) {
    return Optional.ofNullable(entityManager.find(NotificationOutbox.class, id));
  }

  public void save(NotificationOutbox notification) {
    entityManager.persist(notification);
  }

  public void saveAll(List<NotificationOutbox> notifications) {
    notifications.forEach(entityManager::persist);
  }

  public void flush() {
    entityManager.flush();
  }

  @Transactional
  public List<UUID> claimEligible() {
    Instant now = Instant.now();
    List<UUID> ids =
        jdbcClient
            .sql(
                """
                SELECT id
                FROM notification_outbox
                WHERE ((status IN ('PENDING', 'RETRY') AND next_attempt_at <= :now)
                    OR (status = 'PROCESSING' AND last_attempt_at < :staleBefore))
                ORDER BY created_at, id
                FOR UPDATE SKIP LOCKED
                LIMIT :batchSize
                """)
            .param("now", Timestamp.from(now))
            .param(
                "staleBefore",
                Timestamp.from(now.minus(PROCESSING_TIMEOUT_MINUTES, ChronoUnit.MINUTES)))
            .param("batchSize", BATCH_SIZE)
            .query(UUID.class)
            .list();
    ids.stream()
        .map(id -> entityManager.find(NotificationOutbox.class, id))
        .forEach(job -> job.markProcessing(now));
    entityManager.flush();
    return ids;
  }
}
