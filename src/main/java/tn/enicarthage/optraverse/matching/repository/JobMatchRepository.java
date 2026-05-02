package tn.enicarthage.optraverse.matching.repository;

import tn.enicarthage.optraverse.matching.entities.JobMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface JobMatchRepository extends JpaRepository<JobMatch, Long> {
    List<JobMatch> findByResumeAnalysisIdOrderBySimilarityScoreDesc(Long resumeAnalysisId);
    void deleteByResumeAnalysisId(Long resumeAnalysisId);
}