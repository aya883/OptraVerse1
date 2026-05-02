package tn.enicarthage.optraverse.empreinte_numerique.entities;

import tn.enicarthage.optraverse.authAndUser.entities.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "footprint_reports")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class FootprintReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String githubUsername;
    private String stackoverflowUserId;

    private Integer githubScore;
    private Integer stackoverflowScore;
    private Integer overallScore;

    @Column(columnDefinition = "JSON")
    private String recommendations;

    @Column(columnDefinition = "JSON")
    private String topLanguages;

    private Integer publicRepos;
    private Integer followers;
    private Integer starsReceived;

    private Integer soReputation;
    private Integer soAnswerCount;

    @CreationTimestamp
    private LocalDateTime scannedAt;
}