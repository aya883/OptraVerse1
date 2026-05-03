package tn.enicarthage.optraverse.authAndUser.controller;

import tn.enicarthage.optraverse.authAndUser.entities.User;
import tn.enicarthage.optraverse.authAndUser.repository.UserRepository;
import tn.enicarthage.optraverse.authAndUser.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174",
        "http://localhost:5175", "http://localhost:5176",
        "http://localhost:5177", "http://localhost:5178",
        "http://localhost:5179", "http://localhost:5180"},
        allowedHeaders = "*")
public class ProfileController {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    private String resolveRole(User user) {
        return switch (user.getRole().name()) {
            case "JOB_SEEKER" -> "jobseeker";
            case "RECRUITER"  -> "recruiter";
            case "ADMIN"      -> "admin";
            default           -> "jobseeker";
        };
    }

    private Map<String, Object> buildUserMap(User user) {
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id",                user.getId());
        userMap.put("email",             user.getEmail());
        userMap.put("name",              user.getName()           != null ? user.getName()           : "");
        userMap.put("prenom",            user.getPrenom()         != null ? user.getPrenom()         : "");
        userMap.put("phone",             user.getPhone()          != null ? user.getPhone()           : "");
        userMap.put("address",           user.getAddress()        != null ? user.getAddress()         : "");
        userMap.put("cin",               user.getCin()            != null ? user.getCin()             : "");
        userMap.put("company",           user.getCompany()        != null ? user.getCompany()         : "");
        userMap.put("position",          user.getPosition()       != null ? user.getPosition()        : "");
        userMap.put("industry",          user.getIndustry()       != null ? user.getIndustry()        : "");
        userMap.put("website",           user.getWebsite()        != null ? user.getWebsite()         : "");
        userMap.put("profile_picture",   user.getProfilePicture() != null ? user.getProfilePicture() : "");
        userMap.put("company_logo",      user.getCompanyLogo()    != null ? user.getCompanyLogo()     : "");
        userMap.put("role",              resolveRole(user));
        userMap.put("is_active",         true);
        userMap.put("email_verified_at", user.isEmailVerified() ? "2024-01-01" : null);
        userMap.put("token",             jwtUtil.generateToken(user));
        return userMap;
    }

    @PostMapping("/profile")
    public ResponseEntity<?> updateProfile(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> body) {

        String token = authHeader.substring(7);
        String email = jwtUtil.extractEmail(token);
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(404).body("User not found");

        // Common fields
        if (body.get("name")            != null) user.setName(body.get("name"));
        if (body.get("prenom")          != null) user.setPrenom(body.get("prenom"));
        if (body.get("phone")           != null) user.setPhone(body.get("phone"));
        if (body.get("address")         != null) user.setAddress(body.get("address"));
        if (body.get("cin")             != null) user.setCin(body.get("cin"));
        if (body.get("profile_picture") != null) user.setProfilePicture(body.get("profile_picture"));

        // Recruiter fields
        if (body.get("company")         != null) user.setCompany(body.get("company"));
        if (body.get("position")        != null) user.setPosition(body.get("position"));
        if (body.get("industry")        != null) user.setIndustry(body.get("industry"));
        if (body.get("website")         != null) user.setWebsite(body.get("website"));
        if (body.get("company_logo")    != null) user.setCompanyLogo(body.get("company_logo"));

        userRepository.save(user);
        return ResponseEntity.ok(Map.of("user", buildUserMap(user)));
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMe(
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7);
        String email = jwtUtil.extractEmail(token);
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(404).body("User not found");

        return ResponseEntity.ok(Map.of("user", buildUserMap(user)));
    }
}