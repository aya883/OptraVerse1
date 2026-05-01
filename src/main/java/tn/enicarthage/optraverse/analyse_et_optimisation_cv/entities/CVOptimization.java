package tn.enicarthage.optraverse.analyse_et_optimisation_cv.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "cv_optimizations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CVOptimization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analysis_id", nullable = false)
    private ResumeAnalysis originalAnalysis;

    private Integer optimizedScore;

    @Column(columnDefinition = "TEXT")
    private String optimizedCvText;

    @Column(columnDefinition = "JSON")
    private String missingSkills;

    @Column(columnDefinition = "JSON")
    private String suggestedCourses;

    private String targetJobTitle;

    @CreationTimestamp
    private LocalDateTime optimizedAt;
}