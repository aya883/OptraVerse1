package tn.enicarthage.optraverse.analyse_et_optimisation_cv.entities;

import tn.enicarthage.optraverse.authAndUser.entities.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "resume_analyses")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ResumeAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private Integer atsScore;

    @Column(columnDefinition = "JSON")
    private String strengths;

    @Column(columnDefinition = "JSON")
    private String weaknesses;

    @Column(columnDefinition = "JSON")
    private String detectedSkills;

    @Column(columnDefinition = "JSON")
    private String missingSkills;

    @Column(columnDefinition = "JSON")
    private String recommendations;

    private String originalFileName;

    @CreationTimestamp
    private LocalDateTime analyzedAt;
}