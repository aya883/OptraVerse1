package tn.enicarthage.optraverse.analyse_et_optimisation_cv.repository;

import tn.enicarthage.optraverse.analyse_et_optimisation_cv.entities.ResumeAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ResumeAnalysisRepository extends JpaRepository<ResumeAnalysis, Long> {

    List<ResumeAnalysis> findByUserIdOrderByAnalyzedAtDesc(Long userId);
    Optional<ResumeAnalysis> findTopByUserIdOrderByAnalyzedAtDesc(Long userId);
}