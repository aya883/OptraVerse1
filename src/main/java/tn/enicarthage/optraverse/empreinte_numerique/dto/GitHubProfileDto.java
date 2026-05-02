package tn.enicarthage.optraverse.empreinte_numerique.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class GitHubProfileDto {

    private String username;
    private String name;

    @JsonProperty("public_repos")
    private Integer publicRepos;
    private Integer followers;
    private Integer following;

    @JsonProperty("top_languages")
    private List<String> topLanguages;

    @JsonProperty("stars_received")
    private Integer starsReceived;

    @JsonProperty("github_score")
    private Integer githubScore;
}