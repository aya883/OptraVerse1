package tn.enicarthage.optraverse.empreinte_numerique.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import tn.enicarthage.optraverse.authAndUser.entities.User;
import tn.enicarthage.optraverse.authAndUser.repository.UserRepository;
import tn.enicarthage.optraverse.empreinte_numerique.dto.*;
import tn.enicarthage.optraverse.empreinte_numerique.entities.FootprintReport;
import tn.enicarthage.optraverse.empreinte_numerique.repository.FootprintReportRepository;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FootprintService {

    private final FootprintReportRepository footprintRepository;
    private final UserRepository userRepository;
    private final WebClient.Builder webClientBuilder;

    @Value("${python.ai.url}")
    private String pythonUrl;

    public FootprintResponseDto scanFootprint(FootprintRequestDto request, String userEmail) {

        // 1. Récupérer l'utilisateur
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // 2. Appeler Python /footprint
        Map<String, String> body = new java.util.HashMap<>();
        if (request.getGithubUsername() != null)
            body.put("github_username", request.getGithubUsername());
        if (request.getStackoverflowUserId() != null)
            body.put("stackoverflow_user_id", request.getStackoverflowUserId());

        FootprintResponseDto pythonResponse = webClientBuilder.build()
                .post()
                .uri(pythonUrl + "/footprint")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(FootprintResponseDto.class)
                .block();

        if (pythonResponse == null) {
            throw new RuntimeException("Erreur lors de l'appel au service Python");
        }

        // 3. Sauvegarder en BDD
        FootprintReport report = new FootprintReport();
        report.setUser(user);
        report.setGithubUsername(request.getGithubUsername());
        report.setStackoverflowUserId(request.getStackoverflowUserId());
        report.setOverallScore(pythonResponse.getOverallScore());
        report.setRecommendations(toJson(pythonResponse.getRecommendations()));

        if (pythonResponse.getGithub() != null) {
            GitHubProfileDto gh = pythonResponse.getGithub();
            report.setGithubScore(gh.getGithubScore());
            report.setPublicRepos(gh.getPublicRepos());
            report.setFollowers(gh.getFollowers());
            report.setStarsReceived(gh.getStarsReceived());
            report.setTopLanguages(toJson(gh.getTopLanguages()));
        }

        if (pythonResponse.getStackoverflow() != null) {
            StackOverflowProfileDto so = pythonResponse.getStackoverflow();
            report.setStackoverflowScore(so.getStackoverflowScore());
            report.setSoReputation(so.getReputation());
            report.setSoAnswerCount(so.getAnswerCount());
        }

        FootprintReport saved = footprintRepository.save(report);

        // 4. Retourner la réponse avec l'ID sauvegardé
        pythonResponse.setReportId(saved.getId());
        return pythonResponse;
    }

    public List<FootprintReport> getHistory(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        return footprintRepository.findByUserIdOrderByScannedAtDesc(user.getId());
    }

    private String toJson(Object obj) {
        try {
            return new ObjectMapper().writeValueAsString(obj);
        } catch (Exception e) {
            return "[]";
        }
    }
}