package rabbit_mq.rabbit_mq_generic.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import rabbit_mq.rabbit_mq_generic.entity.UserCredential;
import rabbit_mq.rabbit_mq_generic.service.GenericSseService;
import rabbit_mq.rabbit_mq_generic.service.MessageLogService;
import rabbit_mq.rabbit_mq_generic.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final GenericSseService genericSseService;
    private final MessageLogService messageLogService;


    public UserController(UserService userService, GenericSseService genericSseService, MessageLogService messageLogService) {
        this.userService = userService;
        this.genericSseService = genericSseService;
        this.messageLogService = messageLogService;
    }

    @PostMapping(value = "/save-user")
    public ResponseEntity<String> createUser(@RequestBody UserCredential user) {
        try {
            userService.createUser(user);
            return ResponseEntity.ok().build(); // 200 OK, no body
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body("DB Connection Failed that's Why Rollback. Please Check Your Connectivity !");
        }
    }

    @GetMapping(value = "/current_month_data")
    public Iterable<?> getMessages() {
        return messageLogService.getCurrentMonthMessages();
    }

    @DeleteMapping("/{id}")
    public String deleteMessage(@PathVariable Long id) {
        messageLogService.deleteUserMessage(id);
        return "Deleted";
    }

    @GetMapping("/stream")
    public SseEmitter getMessage(){
        return genericSseService.createEmitter();
    }
}
