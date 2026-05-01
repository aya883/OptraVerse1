package tn.enicarthage.optraverse.analyse_et_optimisation_cv.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import java.io.IOException;
import java.util.Map;

@Service
public class CvTextExtractorService {

    private final WebClient webClient;

    public CvTextExtractorService(@Value("${python.ai.url}") String pythonUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(pythonUrl)
                .build();
    }

    public String extractText(MultipartFile file) {
        // Validation extension
        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".pdf")
                && !filename.endsWith(".docx")
                && !filename.endsWith(".txt"))) {
            throw new RuntimeException("Format non supporté. Utilisez PDF, DOCX ou TXT.");
        }

        // Validation taille 10Mo max
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new RuntimeException("Fichier trop volumineux. Max 10MB.");
        }

        try {
            MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
            formData.add("cv", new MultipartInputStreamFileResource(
                    file.getInputStream(), file.getOriginalFilename()));

            Map response = webClient.post()
                    .uri("/extract")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .bodyValue(formData)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            return (String) response.get("cv_text");

        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la lecture du fichier : " + e.getMessage());
        }
    }
}