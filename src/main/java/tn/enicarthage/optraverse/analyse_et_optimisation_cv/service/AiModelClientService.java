package tn.enicarthage.optraverse.analyse_et_optimisation_cv.service;

import tn.enicarthage.optraverse.analyse_et_optimisation_cv.dto.CvOptimizationResponseDto;
import tn.enicarthage.optraverse.analyse_et_optimisation_cv.dto.SkillGapResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.HashMap;
import java.util.Map;

@Service
public class AiModelClientService {

    private final WebClient webClient;

    public AiModelClientService(@Value("${python.ai.url}") String pythonUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(pythonUrl)
                .build();
    }

    public CvOptimizationResponseDto optimizeCv(String cvText) {
        Map<String, String> body = Map.of("candidate_cv_text", cvText);

        return webClient.post()
                .uri("/optimize")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(CvOptimizationResponseDto.class)
                .block();
    }

    public SkillGapResponseDto analyzeSkillGaps(String cvText, String jdText) {
        Map<String, String> body = new HashMap<>();
        body.put("cv_text", cvText);
        body.put("jd_text", jdText != null ? jdText : "");

        return webClient.post()
                .uri("/skill-gaps")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(SkillGapResponseDto.class)
                .block();
    }
}