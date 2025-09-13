package KarlSpringDemo.demo.config;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.bcrypt.*;

@Configuration
public class SecurityBeans {
    @Bean public BCryptPasswordEncoder passwordEncoder() 
    { return new BCryptPasswordEncoder(); }
    
}
