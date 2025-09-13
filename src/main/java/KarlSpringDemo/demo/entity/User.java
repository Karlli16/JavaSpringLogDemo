package KarlSpringDemo.demo.entity;
import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.time.Instant; import java.util.UUID;

@Entity @Table(name="users") @Getter @Setter
public class User {
    @Id @GeneratedValue private UUID id;
    @Column(nullable=false, unique=true) private String email;
    @Column(name="password_hash", nullable=false) private String passwordHash;
    private String fullName;
    @Column(nullable=false) private Instant createdAt = Instant.now();
    private Instant updatedAt;
}