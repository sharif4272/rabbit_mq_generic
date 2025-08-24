package rabbit_mq.rabbit_mq_generic.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rabbit_mq.rabbit_mq_generic.entity.MessageLog;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MessageLogRepository extends JpaRepository<MessageLog, Long> {

    @Query("SELECT m FROM MessageLog m WHERE m.createdAt >= :start AND m.createdAt < :end AND m.isDeleted = false")
    List<MessageLog> findCurrentMonthMessages(LocalDateTime start, LocalDateTime end);

    @Modifying
    @Query("DELETE FROM MessageLog m WHERE m.id = :id")
    void markAsDeleted(@Param(value = "id") Long id);

    @Modifying
    @Query("DELETE FROM MessageLog m WHERE m.createdAt < :cutoff")
    void deleteOldMessages(LocalDateTime cutoff);
}