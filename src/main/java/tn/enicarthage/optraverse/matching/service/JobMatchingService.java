package tn.enicarthage.optraverse.matching.service;

import tn.enicarthage.optraverse.analyse_et_optimisation_cv.entities.ResumeAnalysis;
import tn.enicarthage.optraverse.analyse_et_optimisation_cv.repository.ResumeAnalysisRepository;
import tn.enicarthage.optraverse.analyse_et_optimisation_cv.service.CvTextExtractorService;
import tn.enicarthage.optraverse.matching.dto.JobDto;
import tn.enicarthage.optraverse.matching.dto.JobMatchDto;
import tn.enicarthage.optraverse.matching.dto.SemanticMatchResponseDto;
import tn.enicarthage.optraverse.matching.entities.Job;
import tn.enicarthage.optraverse.matching.entities.JobMatch;
import tn.enicarthage.optraverse.matching.entities.Source;
import tn.enicarthage.optraverse.matching.repository.JobMatchRepository;
import tn.enicarthage.optraverse.matching.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobMatchingService {

    private final JobRepository jobRepository;
    private final JobMatchRepository jobMatchRepository;
    private final ResumeAnalysisRepository resumeAnalysisRepository;
    private final SemanticMatchClientService semanticMatchClient;
    private final CvTextExtractorService extractorService;

    /**
     * Match a CV file against all jobs in DB, save results and return ranked list.
     */
    @Transactional
    public List<JobMatchDto> matchCvToJobs(MultipartFile cvFile, Long analysisId) {
        // Get the resume analysis record
        ResumeAnalysis analysis = resumeAnalysisRepository.findById(analysisId)
                .orElseThrow(() -> new RuntimeException("Analyse introuvable : " + analysisId));

        // Extract CV text
        String cvText = extractorService.extractText(cvFile);

        // Fetch all jobs
        List<Job> allJobs = jobRepository.findAll();
        if (allJobs.isEmpty()) {
            throw new RuntimeException("Aucune offre d'emploi disponible. Veuillez d'abord ajouter des offres.");
        }

        // Call Python for semantic matching
        SemanticMatchResponseDto pythonResponse = semanticMatchClient.matchCvToJobs(cvText, allJobs);

        // Delete previous matches for this analysis
        jobMatchRepository.deleteByResumeAnalysisId(analysisId);

        // Map job_id -> job for fast lookup
        Map<Long, Job> jobMap = allJobs.stream()
                .collect(Collectors.toMap(Job::getId, j -> j));

        // Save new matches
        List<JobMatch> savedMatches = new ArrayList<>();
        if (pythonResponse != null && pythonResponse.getMatches() != null) {
            for (SemanticMatchResponseDto.JobScoreDto score : pythonResponse.getMatches()) {
                Job job = jobMap.get(score.getJobId());
                if (job == null) continue;

                JobMatch match = JobMatch.builder()
                        .resumeAnalysis(analysis)
                        .job(job)
                        .similarityScore(score.getSimilarityScore())
                        .build();
                savedMatches.add(jobMatchRepository.save(match));
            }
        }

        // Return sorted by score descending
        return savedMatches.stream()
                .sorted((a, b) -> Float.compare(b.getSimilarityScore(), a.getSimilarityScore()))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Get previously computed matches for an analysis.
     */
    public List<JobMatchDto> getMatchesForAnalysis(Long analysisId) {
        return jobMatchRepository.findByResumeAnalysisIdOrderBySimilarityScoreDesc(analysisId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Add a job manually (useful for testing before scraping is set up).
     */
    public JobDto addJob(JobDto dto) {
        Job job = Job.builder()
                .title(dto.getTitle())
                .company(dto.getCompany())
                .location(dto.getLocation())
                .description(dto.getDescription())
                .source(dto.getSource() != null ? dto.getSource() : Source.MANUAL)
                .url(dto.getUrl())
                .build();
        return toJobDto(jobRepository.save(job));
    }

    /**
     * Get all jobs.
     */
    public List<JobDto> getAllJobs() {
        return jobRepository.findAll().stream()
                .map(this::toJobDto)
                .collect(Collectors.toList());
    }

    // ── Mappers ──────────────────────────────────────────────────────────────

    private JobMatchDto toDto(JobMatch match) {
        return JobMatchDto.builder()
                .matchId(match.getId())
                .job(toJobDto(match.getJob()))
                .similarityScore(match.getSimilarityScore())
                .similarityPercent(Math.round(match.getSimilarityScore() * 100))
                .matchedAt(match.getMatchedAt())
                .build();
    }

    private JobDto toJobDto(Job job) {
        return JobDto.builder()
                .id(job.getId())
                .title(job.getTitle())
                .company(job.getCompany())
                .location(job.getLocation())
                .description(job.getDescription())
                .source(job.getSource())
                .url(job.getUrl())
                .postedAt(job.getPostedAt())
                .build();
    }
}