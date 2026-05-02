package tn.enicarthage.optraverse.matching.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class SemanticMatchResponseDto {

    @JsonProperty("matches")
    private List<JobScoreDto> matches;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class JobScoreDto {
        @JsonProperty("job_id")
        private Long jobId;

        @JsonProperty("similarity_score")
        private Float similarityScore;
    }
}