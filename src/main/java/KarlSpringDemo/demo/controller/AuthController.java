package KarlSpringDemo.demo.controller;
import KarlSpringDemo.demo.dto.*;
import KarlSpringDemo.demo.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController 
@RequestMapping("/auth") 
@RequiredArgsConstructor
@Tag(name = "认证管理", description = "用户注册、登录等认证相关接口")
public class AuthController {
    private final AuthService auth;

    @PostMapping("/register") 
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "用户注册", description = "创建新用户账户")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "注册成功"),
        @ApiResponse(responseCode = "400", description = "邮箱已存在或数据验证失败")
    })
    public UserResponse register(@Valid @RequestBody RegisterRequest req) { 
        System.out.println("=== REGISTER DEBUG ===");
        System.out.println("Email: " + req.email());
        System.out.println("Password: " + req.password());
        System.out.println("FullName: " + req.fullName());
        System.out.println("=====================");
        return auth.register(req);
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录获取 JWT token")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "登录成功"),
        @ApiResponse(responseCode = "401", description = "用户名或密码错误")
    })
    public Map<String,Object> login(@Valid @RequestBody LoginRequest req){
        var token=auth.login(req);
        return Map.of("accessToken",token,"tokenType","Bearer","expiresIn",3600);
    }
}
