package tn.enicarthage.optraverse.matching.dto;

import tn.enicarthage.optraverse.matching.entities.Source;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class JobDto {
    private Long id;
    private String title;
    private String company;
    private String location;
    private String description;
    private Source source;
    private String url;
    private LocalDateTime postedAt;
}