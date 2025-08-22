package rabbit_mq.rabbit_mq_generic.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import rabbit_mq.rabbit_mq_generic.config.GenericRabbitMQConfig;
import rabbit_mq.rabbit_mq_generic.customAnnotation.MessageType;
import rabbit_mq.rabbit_mq_generic.generic.GenericMessage;

/**
 * A generic producer that can send any Java object through RabbitMQ.
 * Automatically detects message type via:
 *   - @MessageType annotation (preferred), or
 *   - Fallback to simple class name
 */

@Service
public class GenericMessageProducer {

    private final RabbitTemplate rabbitTemplate;

    public GenericMessageProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Send a message with an explicit type tag (e.g., "Order", "urgent-alert")
     */
    public <T> void sendMessage(String type, T payload) {
        GenericMessage<T> message = new GenericMessage<>(type, payload);
        rabbitTemplate.convertAndSend(GenericRabbitMQConfig.EXCHANGE, GenericRabbitMQConfig.ROUTING_KEY, message);
        System.out.println("📤 Sent [" + type + "]: " + payload.getClass().getSimpleName());
    }

    /**
     * Generic send method: Automatically determines the message type.
     * 1. Checks for @MessageType annotation on the class
     * 2. Falls back to class simple name (e.g., "Order", "User")
     */
    public <T> void send(T payload) {
        Class<?> clazz = payload.getClass();

        // Check if the class has @MessageType annotation
        if (clazz.isAnnotationPresent(MessageType.class)) {
            String customType = clazz.getAnnotation(MessageType.class).value();
            sendMessage(customType, payload);
        } else {
            // Fallback: use class name (e.g., "Alert" → "Alert")
            String typeName = clazz.getSimpleName();
            sendMessage(typeName, payload);
        }
    }
}
