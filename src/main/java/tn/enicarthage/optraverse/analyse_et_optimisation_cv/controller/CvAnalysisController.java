package tn.enicarthage.optraverse.analyse_et_optimisation_cv.controller;

import tn.enicarthage.optraverse.analyse_et_optimisation_cv.dto.CvAnalysisResponseDto;
import tn.enicarthage.optraverse.analyse_et_optimisation_cv.service.CvAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/cv")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CvAnalysisController {

    private final CvAnalysisService cvAnalysisService;

    @PostMapping("/analyze")
    public ResponseEntity<CvAnalysisResponseDto> analyzeCv(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "targetJobTitle", required = false) String targetJobTitle) {

        String testEmail = "test@enicar.com";

        CvAnalysisResponseDto response = cvAnalysisService.analyzeAndOptimize(
                file,
                targetJobTitle,
                testEmail
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<List<CvAnalysisResponseDto>> getHistory() {
        String testEmail = "test@enicar.com";
        List<CvAnalysisResponseDto> history = cvAnalysisService.getHistory(testEmail);
        return ResponseEntity.ok(history);
    }
}