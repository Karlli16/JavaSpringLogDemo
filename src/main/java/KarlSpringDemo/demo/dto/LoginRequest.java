package KarlSpringDemo.demo.dto;
import jakarta.validation.constraints.*;
import java.util.UUID;

public record LoginRequest(@Email String email, String password) {}
