package tn.enicarthage.optraverse.matching.service;

import tn.enicarthage.optraverse.matching.dto.SemanticMatchResponseDto;
import tn.enicarthage.optraverse.matching.entities.Job;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SemanticMatchClientService {

    private final WebClient webClient;

    public SemanticMatchClientService(@Value("${python.ai.url}") String pythonUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(pythonUrl)
                .build();
    }

    public SemanticMatchResponseDto matchCvToJobs(String cvText, List<Job> jobs) {
        // Build list of {job_id, description} to send to Python
        List<Map<String, Object>> jobPayloads = jobs.stream()
                .map(job -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("job_id", job.getId());
                    map.put("title", job.getTitle());
                    map.put("description", job.getDescription() != null ? job.getDescription() : "");
                    return map;
                })
                .collect(Collectors.toList());

        Map<String, Object> body = new HashMap<>();
        body.put("cv_text", cvText);
        body.put("jobs", jobPayloads);

        return webClient.post()
                .uri("/match")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(SemanticMatchResponseDto.class)
                .block();
    }
}