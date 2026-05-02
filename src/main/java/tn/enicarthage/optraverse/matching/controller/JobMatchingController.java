package tn.enicarthage.optraverse.matching.controller;

import tn.enicarthage.optraverse.matching.dto.JobDto;
import tn.enicarthage.optraverse.matching.dto.JobMatchDto;
import tn.enicarthage.optraverse.matching.service.JobMatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/matching")
@RequiredArgsConstructor
public class JobMatchingController {

    private final JobMatchingService matchingService;

    /**
     * POST /api/matching/match?analysisId=3
     * Body: multipart/form-data with "file" (CV PDF/DOCX)
     * Returns: ranked list of job matches with similarity scores
     */
    @PostMapping("/match")
    public ResponseEntity<List<JobMatchDto>> matchCvToJobs(
            @RequestParam("file") MultipartFile file,
            @RequestParam("analysisId") Long analysisId) {
        List<JobMatchDto> results = matchingService.matchCvToJobs(file, analysisId);
        return ResponseEntity.ok(results);
    }

    /**
     * GET /api/matching/matches/{analysisId}
     * Returns: previously computed matches for an analysis
     */
    @GetMapping("/matches/{analysisId}")
    public ResponseEntity<List<JobMatchDto>> getMatches(@PathVariable Long analysisId) {
        return ResponseEntity.ok(matchingService.getMatchesForAnalysis(analysisId));
    }

    /**
     * POST /api/matching/jobs
     * Add a job manually (for testing or admin use)
     */
    @PostMapping("/jobs")
    public ResponseEntity<JobDto> addJob(@RequestBody JobDto dto) {
        return ResponseEntity.ok(matchingService.addJob(dto));
    }

    /**
     * GET /api/matching/jobs
     * List all available jobs
     */
    @GetMapping("/jobs")
    public ResponseEntity<List<JobDto>> getAllJobs() {
        return ResponseEntity.ok(matchingService.getAllJobs());
    }
}