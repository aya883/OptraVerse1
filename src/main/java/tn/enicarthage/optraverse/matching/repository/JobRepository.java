package tn.enicarthage.optraverse.matching.repository;

import tn.enicarthage.optraverse.matching.entities.Job;
import tn.enicarthage.optraverse.matching.entities.Source;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findBySource(Source source);
    List<Job> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description);
}