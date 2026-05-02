package tn.enicarthage.optraverse.empreinte_numerique.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class FootprintRequestDto {

    private String githubUsername;
    private String stackoverflowUserId;
}