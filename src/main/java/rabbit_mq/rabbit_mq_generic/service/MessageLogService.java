package rabbit_mq.rabbit_mq_generic.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rabbit_mq.rabbit_mq_generic.entity.MessageLog;
import rabbit_mq.rabbit_mq_generic.generic.GenericMessage;
import rabbit_mq.rabbit_mq_generic.repository.MessageLogRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
public class MessageLogService {

    private final MessageLogRepository repo;
    private final GenericSseService sseService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    public MessageLogService(MessageLogRepository repo, GenericSseService sseService) {
        this.repo = repo;
        this.sseService = sseService;
    }

    @Transactional
    public void logAndBroadcast(GenericMessage<?> message) throws JsonProcessingException {
        String payload = objectMapper.writeValueAsString(message.getPayload());
        MessageLog log = new MessageLog(message.getType(), payload);
        repo.save(log);
        sseService.broadcast(message);
    }

    @Transactional(readOnly = true)
    public Iterable<MessageLog> getCurrentMonthMessages() {
        LocalDate now = LocalDate.now();
        LocalDateTime start = now.withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = now.plusMonths(1).withDayOfMonth(1).atStartOfDay();
        return repo.findCurrentMonthMessages(start, end);
    }

    @Transactional
    public void deleteUserMessage(Long id) {
        repo.markAsDeleted(id);
    }

    @Scheduled(cron = "0 0 0 1 * ?") // 1st of every month at 00:00
    @Transactional
    public void autoDeleteOldMessages() {
        LocalDateTime cutoff = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        System.out.println("📅 Auto-deleting messages older than: " + cutoff);
        repo.deleteOldMessages(cutoff);
    }
}