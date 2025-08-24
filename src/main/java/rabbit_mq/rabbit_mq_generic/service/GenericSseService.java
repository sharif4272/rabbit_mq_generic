package rabbit_mq.rabbit_mq_generic.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import rabbit_mq.rabbit_mq_generic.generic.GenericMessage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class GenericSseService {
    private final List<SseEmitter> emitters = new ArrayList<>();

    private final List<String> messageHistory = new CopyOnWriteArrayList<>(); // Keep last N messages
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final int HISTORY_SIZE = 50; // Keep last 50 messages


    public SseEmitter createEmitter() {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        emitters.add(emitter);
        synchronized (messageHistory) {
            messageHistory.forEach(msg -> {
                try {
                    emitter.send(msg);
                } catch (IOException e) {
                    removeEmitter(emitter);
                }
            });
        }

        emitter.onCompletion(() -> removeEmitter(emitter));
        emitter.onTimeout(() -> removeEmitter(emitter));
        emitter.onError((e) -> removeEmitter(emitter));
        return emitter;
    }

    public void broadcast(GenericMessage<?> message) {
        try {
            String json = objectMapper.writeValueAsString(message);

            // Save to history
            synchronized (messageHistory) {
                messageHistory.add(json);
                // Keep only last N
                while (messageHistory.size() > HISTORY_SIZE) {
                    messageHistory.remove(0);
                }
            }

            // Send to all active emitters
            emitters.removeIf(emitter -> !isEmitterActive(emitter)); // Clean dead ones

            emitters.forEach(emitter -> {
                try {
                    emitter.send(json);
                } catch (IOException e) {
                    System.err.println("SSE send failed: " + e.getMessage());
                    removeEmitter(emitter);
                }
            });

        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }
    private boolean isEmitterActive(SseEmitter emitter) {
        try {
            // Try sending empty comment to test connection
            emitter.send(SseEmitter.event().comment(""));
            return true;
        } catch (IOException e) {
            return false;
        }
    }


    private void removeEmitter(SseEmitter emitter) {
        synchronized (emitters) {
            emitters.remove(emitter);
        }
    }
}
