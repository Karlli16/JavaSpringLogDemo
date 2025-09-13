package KarlSpringDemo.demo.dto;
import jakarta.validation.constraints.*;
import java.util.UUID;

public record UserResponse(UUID id, String email, String fullName) {}
