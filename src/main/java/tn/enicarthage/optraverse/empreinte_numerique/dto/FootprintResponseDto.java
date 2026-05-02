package tn.enicarthage.optraverse.empreinte_numerique.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class FootprintResponseDto {

    private Long reportId;
    private GitHubProfileDto github;
    private StackOverflowProfileDto stackoverflow;

    @JsonProperty("overall_score")
    private Integer overallScore;

    private List<String> recommendations;
}