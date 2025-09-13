package KarlSpringDemo.demo.config;
import KarlSpringDemo.demo.service.JwtService;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component

public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    public JwtAuthFilter(JwtService jwt) {this.jwt = jwt;}

    @Override
    protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain) 
    throws ServletException, IOException {
        System.out.println("=== JWT FILTER DEBUG ===");
        System.out.println("Request URI: " + req.getRequestURI());
        System.out.println("Request Method: " + req.getMethod());
        
        String h =req.getHeader("Authorization");
        System.out.println("Authorization Header: " + h);
        
        if (StringUtils.hasText(h) && h.startsWith("Bearer ")) {
            String token = h.substring(7);
            System.out.println("JWT Token: " + token);
                try {
                    var jws=jwt.parse(token);
                    var uid=UUID.fromString(jws.getBody().getSubject());
                    var auth=new UsernamePasswordAuthenticationToken(uid,null,List.of());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                    System.out.println("JWT Token parsed successfully for user: " + uid);
                    System.out.println("Authentication set in SecurityContext: " + auth);
                    System.out.println("Principal: " + auth.getPrincipal());
                    System.out.println("Principal type: " + auth.getPrincipal().getClass());
                    System.out.println("Authenticated: " + auth.isAuthenticated());
                } catch (Exception e){
                    System.out.println("JWT Token parsing failed: " + e.getMessage());
                    e.printStackTrace();
                }
        } else {
            System.out.println("No JWT Token found - proceeding without authentication");
        }
        System.out.println("========================");
        System.out.println("About to call chain.doFilter()...");
        chain.doFilter(req, res);
        System.out.println("chain.doFilter() completed");
    }
        

}
