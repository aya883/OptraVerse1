package tn.enicarthage.optraverse.analyse_et_optimisation_cv.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CvAnalysisResponseDto {

    private Long analysisId;
    private Integer originalCvScore;
    private Integer optimizedCvScore;
    private String optimizedCvText;
    private List<String> improvements;
    private List<String> atsKeywords;
    private List<SkillGapDto> skillGaps;
    private Integer matchScore;
    private String originalFileName;
    private LocalDateTime analyzedAt;
}