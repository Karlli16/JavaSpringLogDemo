package KarlSpringDemo.demo.dto;
import jakarta.validation.constraints.*;
import java.util.UUID;

public record UpdateUserRequest(String fullName) {}