package rabbit_mq.rabbit_mq_generic.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import rabbitMQ.rabbit_MQ.producer.MessageProducer;

@Controller
public class RabbitMQTestController {

    private final MessageProducer producer;

    public RabbitMQTestController(MessageProducer producer) {
        this.producer = producer;
    }

    // Serve HTML page
    @GetMapping("/")
    public String index() {
        return "message";
    }

    @PostMapping("/send")
    @ResponseBody
    public String sendMessage(@RequestBody String message) {
        producer.sendMessage(message);
        return "message";
    }
}
