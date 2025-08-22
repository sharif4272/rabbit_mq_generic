package rabbit_mq.rabbit_mq_generic.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import rabbit_mq.rabbit_mq_generic.generic.GenericMessage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class GenericSseService {
    private final List<SseEmitter> emitters = new ArrayList<>();
    private final List<String> messageHistory = new ArrayList<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SseEmitter createEmitter() {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);

        synchronized (emitters) {
            emitters.add(emitter);
        }

        // Replay past messages
        synchronized (messageHistory) {
            for (String msg : messageHistory) {
                try {
                    emitter.send(msg);
                } catch (IOException e) {
                    removeEmitter(emitter);
                }
            }
        }

        emitter.onCompletion(() -> removeEmitter(emitter));
        emitter.onTimeout(() -> removeEmitter(emitter));
        return emitter;
    }

    public void broadcast(GenericMessage<?> message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            synchronized (messageHistory) {
                messageHistory.add(json);
            }
            synchronized (emitters) {
                emitters.forEach(emitter -> {
                    try {
                        emitter.send(json);
                    } catch (IOException e) {
                        removeEmitter(emitter);
                    }
                });
            }
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    private void removeEmitter(SseEmitter emitter) {
        synchronized (emitters) {
            emitters.remove(emitter);
        }
    }
}
