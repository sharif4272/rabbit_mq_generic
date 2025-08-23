package rabbit_mq.rabbit_mq_generic.controller;

import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<String> createUser(@RequestBody UserCredential user) {
        try {
            userService.createUser(user);
            return ResponseEntity.ok().build(); // 200 OK, no body
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/stream")
    public SseEmitter getMessage(){
        return genericSseService.createEmitter();
    }
}
