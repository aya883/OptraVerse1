package tn.enicarthage.optraverse.matching.controller;

import tn.enicarthage.optraverse.matching.dto.JobDto;
import tn.enicarthage.optraverse.matching.service.JobScrapingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/scraping")
@RequiredArgsConstructor
public class JobScrapingController {

    private final JobScrapingService scrapingService;

    /**
     * POST /api/scraping/scrape?keywords=Python&location=Dubai&maxPerSource=10
     */
    @PostMapping("/scrape")
    public ResponseEntity<List<JobDto>> scrapeJobs(
            @RequestParam String keywords,
            @RequestParam(defaultValue = "") String location,
            @RequestParam(defaultValue = "10") int maxPerSource) {
        List<JobDto> jobs = scrapingService.scrapeAndSave(keywords, location, maxPerSource);
        return ResponseEntity.ok(jobs);
    }
}