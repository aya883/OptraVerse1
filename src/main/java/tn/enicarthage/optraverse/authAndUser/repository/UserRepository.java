package tn.enicarthage.optraverse.authAndUser.repository;

import tn.enicarthage.optraverse.authAndUser.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByVerificationToken(String token);   // ← NOUVEAU
    Optional<User> findByResetPasswordToken(String token);  // ← NOUVEAU
    boolean existsByEmail(String email);
}