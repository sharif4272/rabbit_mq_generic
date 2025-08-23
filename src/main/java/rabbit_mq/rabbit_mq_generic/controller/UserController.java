package rabbit_mq.rabbit_mq_generic.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import rabbit_mq.rabbit_mq_generic.entity.UserCredential;
import rabbit_mq.rabbit_mq_generic.service.GenericSseService;
import rabbit_mq.rabbit_mq_generic.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final GenericSseService genericSseService;

    public UserController(UserService userService, GenericSseService genericSseService) {
        this.userService = userService;
        this.genericSseService = genericSseService;
    }

    @PostMapping(value = "/save-user")
    public String createUser(@RequestBody UserCredential user) {
        try {
            userService.createUser(user);
            return "User created";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    @GetMapping("/stream")
    public SseEmitter getMessage(){
        return genericSseService.createEmitter();
    }
}
