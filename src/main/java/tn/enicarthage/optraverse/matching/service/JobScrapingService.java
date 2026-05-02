package tn.enicarthage.optraverse.matching.service;

import tn.enicarthage.optraverse.matching.dto.JobDto;
import tn.enicarthage.optraverse.matching.entities.Job;
import tn.enicarthage.optraverse.matching.entities.Source;
import tn.enicarthage.optraverse.matching.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobScrapingService {

    private final JobScrapingClientService scrapingClient;
    private final JobRepository jobRepository;

    public List<JobDto> scrapeAndSave(String keywords, String location, int maxPerSource) {
        JobScrapingClientService.ScrapeResponse response =
                scrapingClient.scrapeJobs(keywords, location, maxPerSource);

        if (response == null || response.getJobs() == null) {
            return List.of();
        }

        return response.getJobs().stream()
                .filter(j -> j.getTitle() != null && !j.getTitle().isBlank())
                .map(j -> {
                    Job job = Job.builder()
                            .title(j.getTitle())
                            .company(j.getCompany())
                            .location(j.getLocation())
                            .description(j.getDescription())
                            .url(j.getUrl())
                            .source(mapSource(j.getSource()))
                            .build();
                    Job saved = jobRepository.save(job);
                    return JobDto.builder()
                            .id(saved.getId())
                            .title(saved.getTitle())
                            .company(saved.getCompany())
                            .location(saved.getLocation())
                            .description(saved.getDescription())
                            .source(saved.getSource())
                            .url(saved.getUrl())
                            .postedAt(saved.getPostedAt())
                            .build();
                })
                .collect(Collectors.toList());
    }

    private Source mapSource(String source) {
        if (source == null) return Source.MANUAL;
        return switch (source.toLowerCase()) {
            case "bayt.com" -> Source.BAYT;
            case "linkedin" -> Source.LINKEDIN;
            case "indeed" -> Source.INDEED;
            default -> Source.MANUAL;
        };
    }
}