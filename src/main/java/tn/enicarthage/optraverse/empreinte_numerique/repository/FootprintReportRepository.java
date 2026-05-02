package tn.enicarthage.optraverse.empreinte_numerique.repository;

import tn.enicarthage.optraverse.empreinte_numerique.entities.FootprintReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FootprintReportRepository extends JpaRepository<FootprintReport, Long> {

    // Historique des scans d'un utilisateur
    List<FootprintReport> findByUserIdOrderByScannedAtDesc(Long userId);

    // Dernier scan d'un utilisateur
    Optional<FootprintReport> findTopByUserIdOrderByScannedAtDesc(Long userId);
}