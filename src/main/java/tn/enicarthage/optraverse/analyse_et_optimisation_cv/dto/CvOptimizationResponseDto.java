package tn.enicarthage.optraverse.analyse_et_optimisation_cv.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CvOptimizationResponseDto {

    @JsonProperty("original_cv_score")
    private Integer originalCvScore;

    @JsonProperty("optimized_cv_score")
    private Integer optimizedCvScore;

    @JsonProperty("optimized_cv_text")
    private String optimizedCvText;

    @JsonProperty("improvements")
    private List<String> improvements;

    @JsonProperty("ats_keywords")
    private List<String> atsKeywords;

    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
}