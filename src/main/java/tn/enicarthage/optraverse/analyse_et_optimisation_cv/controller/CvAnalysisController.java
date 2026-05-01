package tn.enicarthage.optraverse.analyse_et_optimisation_cv.controller;

import tn.enicarthage.optraverse.analyse_et_optimisation_cv.dto.CvAnalysisResponseDto;
import tn.enicarthage.optraverse.analyse_et_optimisation_cv.service.CvAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/cv")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CvAnalysisController {

    private final CvAnalysisService cvAnalysisService;

    // POST /api/cv/analyze
    // Upload CV + analyse + optimisation
    @PostMapping("/analyze")
    public ResponseEntity<CvAnalysisResponseDto> analyzeCv(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "targetJobTitle", required = false) String targetJobTitle,
            @AuthenticationPrincipal UserDetails userDetails) {

        CvAnalysisResponseDto response = cvAnalysisService.analyzeAndOptimize(
                file,
                targetJobTitle,
                userDetails.getUsername()
        );
        return ResponseEntity.ok(response);
    }

    // GET /api/cv/history
    // Historique des analyses de l'utilisateur connecté
    @GetMapping("/history")
    public ResponseEntity<List<CvAnalysisResponseDto>> getHistory(
            @AuthenticationPrincipal UserDetails userDetails) {

        List<CvAnalysisResponseDto> history = cvAnalysisService.getHistory(
                userDetails.getUsername()
        );
        return ResponseEntity.ok(history);
    }
}