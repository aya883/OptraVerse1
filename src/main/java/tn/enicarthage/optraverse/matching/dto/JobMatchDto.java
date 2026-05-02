package tn.enicarthage.optraverse.matching.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class JobMatchDto {
    private Long matchId;
    private JobDto job;
    private Float similarityScore;
    private Integer similarityPercent; // score * 100 for display
    private LocalDateTime matchedAt;
}