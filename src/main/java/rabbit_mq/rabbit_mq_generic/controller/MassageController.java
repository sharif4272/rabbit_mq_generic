package rabbit_mq.rabbit_mq_generic.controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import rabbit_mq.rabbit_mq_generic.service.GenericSseService;

@RestController
public class MassageController {

    private final GenericSseService service;

    public MassageController(GenericSseService service) {
        this.service = service;
    }


    @GetMapping("/stream")
    public SseEmitter getMessage(){
        return service.createEmitter();
    }
}
