package tn.enicarthage.optraverse.matching.service;

import tn.enicarthage.optraverse.matching.dto.JobDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.List;
import java.util.Map;

@Service
public class JobScrapingClientService {

    private final WebClient webClient;

    public JobScrapingClientService(@Value("${python.ai.url}") String pythonUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(pythonUrl)
                .codecs(c -> c.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
                .build();
    }

    public ScrapeResponse scrapeJobs(String keywords, String location, int maxPerSource) {
        Map<String, Object> body = Map.of(
                "keywords", keywords,
                "location", location,
                "max_per_source", maxPerSource,
                "sources", List.of("bayt", "linkedin", "indeed")
        );

        return webClient.post()
                .uri("/scrape-jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(ScrapeResponse.class)
                .block();
    }

    @Getter @Setter @NoArgsConstructor
    public static class ScrapeResponse {
        private int total;
        private List<ScrapedJobDto> jobs;
    }

    @Getter @Setter @NoArgsConstructor
    public static class ScrapedJobDto {
        private String title;
        private String company;
        private String location;
        private String description;
        private String source;
        private String url;
        private String category;

        @JsonProperty("experience_level")
        private String experienceLevel;

        @JsonProperty("employment_type")
        private String employmentType;
    }
}