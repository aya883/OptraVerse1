package tn.enicarthage.optraverse.analyse_et_optimisation_cv.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class SkillGapResponseDto {

    private List<SkillGapDto> skillGaps;
    private Integer matchScore;
    private LocalDateTime timestamp;
}