package tn.enicarthage.optraverse.empreinte_numerique.controller;

import tn.enicarthage.optraverse.empreinte_numerique.dto.FootprintRequestDto;
import tn.enicarthage.optraverse.empreinte_numerique.dto.FootprintResponseDto;
import tn.enicarthage.optraverse.empreinte_numerique.service.FootprintService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/footprint")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FootprintController {

    private final FootprintService footprintService;

    // POST /api/footprint/scan
    @PostMapping("/scan")
    public ResponseEntity<FootprintResponseDto> scan(
            @RequestBody FootprintRequestDto request) {

        String testEmail = "test@enicar.com";
        FootprintResponseDto response = footprintService.scanFootprint(request, testEmail);
        return ResponseEntity.ok(response);
    }

    // GET /api/footprint/history
    @GetMapping("/history")
    public ResponseEntity<?> getHistory() {
        String testEmail = "test@enicar.com";
        return ResponseEntity.ok(footprintService.getHistory(testEmail));
    }
}