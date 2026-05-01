package tn.enicarthage.optraverse.authAndUser.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    private String language;

    private boolean emailVerified = false;

    private String verificationToken;      // ← NOUVEAU

    private String resetPasswordToken;     // ← NOUVEAU

    @CreationTimestamp
    private LocalDateTime createdAt;       // ← NOUVEAU
}