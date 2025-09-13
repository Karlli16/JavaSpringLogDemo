package KarlSpringDemo.demo.service;
import KarlSpringDemo.demo.dto.RegisterRequest;
import KarlSpringDemo.demo.dto.UserResponse;
import KarlSpringDemo.demo.dto.LoginRequest;
import KarlSpringDemo.demo.entity.User;
import KarlSpringDemo.demo.entity.UserRepository;
import lombok.RequiredArgsConstructor; 
import org.springframework.http.HttpStatus; 
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service; 
import org.springframework.transaction.annotation.Transactional; 
import org.springframework.web.server.ResponseStatusException;


@Service @RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final BCryptPasswordEncoder encoder;
    private final JwtService jwt;
    private final EventPublisherService eventPublisher;


    @Transactional
    public UserResponse register(RegisterRequest req) {
        
        users.findByEmail(req.email()).ifPresent(u-> {
            System.out.println("Email already exists: " + req.email());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already exists");
        });
        
        System.out.println("Creating new user...");
        var u = new User();
        u.setEmail(req.email());
        u.setPasswordHash(encoder.encode(req.password()));
        u.setFullName(req.fullName());
        var saved = users.save(u);
        
        eventPublisher.publishUserEvent(saved.getId().toString(), "USER_CREATED", saved);
        return new UserResponse(saved.getId(), saved.getEmail(), saved.getFullName());
    }

    public String login(LoginRequest req) {
        try {
            var u = users.findByEmail(req.email()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
            if (!encoder.matches(req.password(), u.getPasswordHash())) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
            }
            String token = jwt.generate(u.getId(),u.getEmail());
            eventPublisher.publishUserEvent(u.getId().toString(), "USER_LOGGED_IN", u);
            return token;
        } catch (Exception e) {
            System.err.println("Login error: " + e.getMessage());
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Login failed: " + e.getMessage());
        }
    }
        
}
