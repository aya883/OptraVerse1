package tn.enicarthage.optraverse.analyse_et_optimisation_cv.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CvOptimizationResponseDto {

    private Integer originalCvScore;
    private Integer optimizedCvScore;
    private String optimizedCvText;
    private List<String> improvements;
    private List<String> atsKeywords;
    private LocalDateTime timestamp;
}