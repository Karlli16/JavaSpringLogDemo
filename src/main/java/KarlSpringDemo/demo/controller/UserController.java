package KarlSpringDemo.demo.controller;
import KarlSpringDemo.demo.dto.*;
import KarlSpringDemo.demo.entity.User;
import KarlSpringDemo.demo.entity.UserRepository;
import KarlSpringDemo.demo.service.EventPublisherService;
import lombok.RequiredArgsConstructor; 
import org.springframework.http.HttpStatus; 
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant; 
import java.util.UUID;

@RestController @RequestMapping("/users") @RequiredArgsConstructor
public class UserController {
    private final UserRepository users;
    private final EventPublisherService eventPublisher;

    @GetMapping("/{id}")
    public UserResponse get(@PathVariable UUID id,Authentication auth){
        
        ensureSelf(id,auth);
        var u=users.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        return new UserResponse(u.getId(),u.getEmail(),u.getFullName());
    }

    @PatchMapping("/{id}")
    public UserResponse patch(@PathVariable UUID id, @RequestBody UpdateUserRequest req,Authentication auth){
        ensureSelf(id,auth);
        var u =users.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (req.fullName()!=null) u.setFullName(req.fullName());
        u.setUpdatedAt(Instant.now());
        var saved=users.save(u);
        
        // 发送用户更新事件
        eventPublisher.publishUserEvent(
            saved.getId().toString(), 
            "USER_UPDATED", 
            saved
        );
        
        return new UserResponse(saved.getId(),saved.getEmail(),saved.getFullName());
    }

    private void ensureSelf(UUID id, Authentication auth){

        
        if (auth==null|| auth.getPrincipal()==null || !id.equals(auth.getPrincipal())){
            System.out.println("Access denied - ID mismatch or no auth");
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }
        System.out.println("Access granted");
    }
}

