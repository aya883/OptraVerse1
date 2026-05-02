package tn.enicarthage.optraverse.matching.entities;

import tn.enicarthage.optraverse.analyse_et_optimisation_cv.entities.ResumeAnalysis;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "job_matches")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class JobMatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_analysis_id", nullable = false)
    private ResumeAnalysis resumeAnalysis;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Column(nullable = false)
    private Float similarityScore;

    @Column(updatable = false)
    private LocalDateTime matchedAt;

    @PrePersist
    protected void onCreate() {
        this.matchedAt = LocalDateTime.now();
    }
}