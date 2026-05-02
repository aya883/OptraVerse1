package tn.enicarthage.optraverse.empreinte_numerique.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.util.Map;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class StackOverflowProfileDto {

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("display_name")
    private String displayName;

    private Integer reputation;

    @JsonProperty("badge_counts")
    private Map<String, Integer> badgeCounts;

    @JsonProperty("answer_count")
    private Integer answerCount;

    @JsonProperty("question_count")
    private Integer questionCount;

    @JsonProperty("stackoverflow_score")
    private Integer stackoverflowScore;
}