package rabbit_mq.rabbit_mq_generic.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import rabbit_mq.rabbit_mq_generic.config.GenericRabbitMQConfig;
import rabbit_mq.rabbit_mq_generic.generic.GenericMessage;
import rabbit_mq.rabbit_mq_generic.service.GenericSseService;

@Service
public class GenericMessageConsumer {

    private final GenericSseService sseService;

    public GenericMessageConsumer(GenericSseService sseService) {
        this.sseService = sseService;
    }


    @RabbitListener(queues = GenericRabbitMQConfig.QUEUE)
    public void receive(GenericMessage<?> message) {
        System.out.println("Received [" + message.getType() + "]: " + message.getPayload());
        sseService.broadcast(message);
    }
}
