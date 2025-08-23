package rabbit_mq.rabbit_mq_generic.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import rabbit_mq.rabbit_mq_generic.entity.UserCredential;
import rabbit_mq.rabbit_mq_generic.producer.GenericMessageProducer;

@Controller
public class RabbitMQTestController {

    private final GenericMessageProducer producer;

    public RabbitMQTestController(GenericMessageProducer producer) {
        this.producer = producer;
    }


    // Serve HTML page
    @GetMapping("/")
    public String index() {
        return "userInfo/userInfo";
    }



    @PostMapping("/send/user")
    @ResponseBody
    public ResponseEntity<String> sendUser(@RequestBody UserCredential user) {
        producer.send(user); // ✅ Auto-sends as type "User"
        return ResponseEntity.ok("User sent!");
    }

}
