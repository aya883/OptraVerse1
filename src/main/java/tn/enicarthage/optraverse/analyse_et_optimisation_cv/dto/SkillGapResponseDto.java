package tn.enicarthage.optraverse.analyse_et_optimisation_cv.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class SkillGapResponseDto {

    @JsonProperty("skill_gaps")
    private List<SkillGapDto> skillGaps = new ArrayList<>();

    @JsonProperty("match_score")
    private Integer matchScore;

    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
}