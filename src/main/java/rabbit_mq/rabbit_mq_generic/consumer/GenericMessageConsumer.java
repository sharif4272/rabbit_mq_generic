package rabbit_mq.rabbit_mq_generic.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import rabbit_mq.rabbit_mq_generic.config.GenericRabbitMQConfig;
import rabbit_mq.rabbit_mq_generic.generic.GenericMessage;
import rabbit_mq.rabbit_mq_generic.service.GenericSseService;
import rabbit_mq.rabbit_mq_generic.service.MessageLogService;

@Service
public class GenericMessageConsumer {

    private final GenericSseService sseService;
    private final MessageLogService messageLogService;

    public GenericMessageConsumer(GenericSseService sseService, MessageLogService messageLogService) {
        this.sseService = sseService;
        this.messageLogService = messageLogService;
    }


//    @RabbitListener(queues = GenericRabbitMQConfig.QUEUE)
//    public void receive(GenericMessage<?> message) {
//        System.out.println("Received [" + message.getType() + "]: " + message.getPayload());
//        sseService.broadcast(message);
//    }

    @RabbitListener(queues = GenericRabbitMQConfig.QUEUE)
    public void receive(GenericMessage<?> message) {
        try {
            messageLogService.logAndBroadcast(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
