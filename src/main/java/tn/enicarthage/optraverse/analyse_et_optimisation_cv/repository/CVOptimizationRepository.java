package tn.enicarthage.optraverse.analyse_et_optimisation_cv.repository;

import tn.enicarthage.optraverse.analyse_et_optimisation_cv.entities.CVOptimization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CVOptimizationRepository extends JpaRepository<CVOptimization, Long> {

    List<CVOptimization> findByOriginalAnalysisIdOrderByOptimizedAtDesc(Long analysisId);
    List<CVOptimization> findByOriginalAnalysisUserIdOrderByOptimizedAtDesc(Long userId);
}