package KarlSpringDemo.demo.dto;
import jakarta.validation.constraints.*;
import java.util.UUID;

public record RegisterRequest(@Email String email, @Size(min=8) String password, String fullName) {}

