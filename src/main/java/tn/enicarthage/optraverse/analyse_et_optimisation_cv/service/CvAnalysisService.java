package tn.enicarthage.optraverse.analyse_et_optimisation_cv.service;



import tn.enicarthage.optraverse.analyse_et_optimisation_cv.dto.CvAnalysisResponseDto;
import tn.enicarthage.optraverse.analyse_et_optimisation_cv.dto.CvOptimizationResponseDto;
import tn.enicarthage.optraverse.analyse_et_optimisation_cv.dto.SkillGapDto;
import tn.enicarthage.optraverse.analyse_et_optimisation_cv.dto.SkillGapResponseDto;
import tn.enicarthage.optraverse.analyse_et_optimisation_cv.entities.CVOptimization;
import tn.enicarthage.optraverse.analyse_et_optimisation_cv.entities.ResumeAnalysis;
import tn.enicarthage.optraverse.analyse_et_optimisation_cv.repository.CVOptimizationRepository;
import tn.enicarthage.optraverse.analyse_et_optimisation_cv.repository.ResumeAnalysisRepository;
import tn.enicarthage.optraverse.authAndUser.entities.User;
import tn.enicarthage.optraverse.authAndUser.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
@Service
@RequiredArgsConstructor
public class CvAnalysisService {

    private final CvTextExtractorService extractorService;
    private final AiModelClientService aiModelClient;
    private final ResumeAnalysisRepository analysisRepository;
    private final CVOptimizationRepository optimizationRepository;
    private final UserRepository userRepository;

    public CvAnalysisResponseDto analyzeAndOptimize(MultipartFile file,
                                                    String targetJobTitle,
                                                    String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        String cvText = extractorService.extractText(file);

        CvOptimizationResponseDto optimizationResult = aiModelClient.optimizeCv(cvText);

        SkillGapResponseDto skillGapResult = aiModelClient.analyzeSkillGaps(cvText, targetJobTitle);

        ResumeAnalysis analysis = new ResumeAnalysis();
        analysis.setUser(user);
        analysis.setAtsScore(optimizationResult.getOriginalCvScore());
        analysis.setOriginalFileName(file.getOriginalFilename());
        analysis.setRecommendations(toJson(optimizationResult.getImprovements()));
        analysis.setDetectedSkills(toJson(optimizationResult.getAtsKeywords()));
        ResumeAnalysis savedAnalysis = analysisRepository.save(analysis);

        CVOptimization optimization = new CVOptimization();
        optimization.setOriginalAnalysis(savedAnalysis);
        optimization.setOptimizedScore(optimizationResult.getOptimizedCvScore());
        optimization.setOptimizedCvText(optimizationResult.getOptimizedCvText());
        optimization.setTargetJobTitle(targetJobTitle);
        List<SkillGapDto> skillGaps = skillGapResult.getSkillGaps();
        optimization.setMissingSkills(toJson(
                skillGaps != null
                        ? skillGaps.stream().map(SkillGapDto::getSkill).toList()
                        : List.of()));
        optimizationRepository.save(optimization);

        return buildResponse(savedAnalysis, optimizationResult, skillGapResult);
    }

    public List<CvAnalysisResponseDto> getHistory(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        return analysisRepository.findByUserIdOrderByAnalyzedAtDesc(user.getId())
                .stream()
                .map(this::buildResponseFromEntity)
                .toList();
    }

    private String toJson(List<String> list) {
        try {
            return new ObjectMapper().writeValueAsString(list);
        } catch (Exception e) {
            return "[]";
        }
    }

    private CvAnalysisResponseDto buildResponse(ResumeAnalysis analysis,
                                                CvOptimizationResponseDto opt,
                                                SkillGapResponseDto gaps) {
        CvAnalysisResponseDto dto = new CvAnalysisResponseDto();
        dto.setAnalysisId(analysis.getId());
        dto.setOriginalCvScore(opt.getOriginalCvScore());
        dto.setOptimizedCvScore(opt.getOptimizedCvScore());
        dto.setOptimizedCvText(opt.getOptimizedCvText());
        dto.setImprovements(opt.getImprovements());
        dto.setAtsKeywords(opt.getAtsKeywords());
        dto.setSkillGaps(gaps.getSkillGaps());
        dto.setMatchScore(gaps.getMatchScore());
        dto.setOriginalFileName(analysis.getOriginalFileName());
        dto.setAnalyzedAt(analysis.getAnalyzedAt());
        return dto;
    }

    private CvAnalysisResponseDto buildResponseFromEntity(ResumeAnalysis a) {
        CvAnalysisResponseDto dto = new CvAnalysisResponseDto();
        dto.setAnalysisId(a.getId());
        dto.setOriginalCvScore(a.getAtsScore());
        dto.setOriginalFileName(a.getOriginalFileName());
        dto.setAnalyzedAt(a.getAnalyzedAt());
        return dto;
    }
}