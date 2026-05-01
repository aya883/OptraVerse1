package tn.enicarthage.optraverse.analyse_et_optimisation_cv.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class SkillGapDto {

    private String skill;
    private String suggestion;
    private String priority; // "low", "medium", "high"
}