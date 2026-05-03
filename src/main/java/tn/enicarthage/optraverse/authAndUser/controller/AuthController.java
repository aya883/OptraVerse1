package tn.enicarthage.optraverse.authAndUser.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.multipart.MultipartFile;
import tn.enicarthage.optraverse.authAndUser.entities.Role;
import tn.enicarthage.optraverse.authAndUser.entities.User;
import tn.enicarthage.optraverse.authAndUser.repository.UserRepository;
import tn.enicarthage.optraverse.authAndUser.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:5175",
        "http://localhost:5176", "http://localhost:5177", "http://localhost:5178",
        "http://localhost:5179", "http://localhost:5180"},
        allowedHeaders = "*",
        methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.OPTIONS})
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // ✅ Reusable role resolver
    private String resolveRole(User user) {
        return switch (user.getRole().name()) {
            case "JOB_SEEKER" -> "jobseeker";
            case "RECRUITER"  -> "recruiter";
            case "ADMIN"      -> "admin";
            default           -> "jobseeker";
        };
    }

    // ✅ Reusable user map builder
    private Map<String, Object> buildUserMap(User user, String token) {
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id",              user.getId());
        userMap.put("email",           user.getEmail());
        userMap.put("name",            user.getName()           != null ? user.getName()           : "");
        userMap.put("prenom",          user.getPrenom()         != null ? user.getPrenom()         : "");
        userMap.put("phone",           user.getPhone()          != null ? user.getPhone()           : "");
        userMap.put("address",         user.getAddress()        != null ? user.getAddress()         : "");
        userMap.put("cin",             user.getCin()            != null ? user.getCin()             : "");
        userMap.put("company",         user.getCompany()        != null ? user.getCompany()         : "");
        userMap.put("position",        user.getPosition()       != null ? user.getPosition()        : "");
        userMap.put("industry",        user.getIndustry()       != null ? user.getIndustry()        : "");
        userMap.put("website",         user.getWebsite()        != null ? user.getWebsite()         : "");
        userMap.put("profile_picture", user.getProfilePicture() != null ? user.getProfilePicture() : "");
        userMap.put("company_logo",    user.getCompanyLogo()    != null ? user.getCompanyLogo()     : "");
        userMap.put("role",            resolveRole(user));
        userMap.put("is_active",       true);
        userMap.put("email_verified_at", user.isEmailVerified() ? "2024-01-01" : null);
        userMap.put("created_at",      "2024-01-01");
        userMap.put("updated_at",      "2024-01-01");
        userMap.put("token",           token);
        return userMap;
    }

    @PostMapping(value = "/register")
    public ResponseEntity<?> register(
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String prenom,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String cin,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) String website,
            @RequestParam(required = false) MultipartFile resume,
            @RequestParam(required = false) MultipartFile company_logo) {

        if (userRepository.findByEmail(email).isPresent()) {
            return ResponseEntity.badRequest().body("Email already exists");
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmailVerified(true);

        if ("recruiter".equals(role)) {
            user.setRole(Role.RECRUITER);
        } else {
            user.setRole(Role.JOB_SEEKER);
        }

        if (name     != null) user.setName(name);
        if (prenom   != null) user.setPrenom(prenom);
        if (phone    != null) user.setPhone(phone);
        if (cin      != null) user.setCin(cin);
        if (company  != null) user.setCompany(company);
        if (position != null) user.setPosition(position);
        if (industry != null) user.setIndustry(industry);
        if (website  != null) user.setWebsite(website);

        // ✅ Save resume for job seeker
        try {
            if (resume != null && !resume.isEmpty()) {
                String filename = UUID.randomUUID() + "_" + resume.getOriginalFilename();
                Path path = Paths.get("uploads/resumes/" + filename);
                Files.createDirectories(path.getParent());
                Files.write(path, resume.getBytes());
                user.setProfilePicture(filename);
            }

            // ✅ Save logo for recruiter
            if (company_logo != null && !company_logo.isEmpty()) {
                String filename = UUID.randomUUID() + "_" + company_logo.getOriginalFilename();
                Path path = Paths.get("uploads/logos/" + filename);
                Files.createDirectories(path.getParent());
                Files.write(path, company_logo.getBytes());
                user.setCompanyLogo(filename);
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("File upload failed: " + e.getMessage());
        }

        userRepository.save(user);

        String token = jwtUtil.generateToken(user);
        return ResponseEntity.ok(Map.of("user", buildUserMap(user, token), "message", "Registration successful"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user);
        return ResponseEntity.ok(Map.of("user", buildUserMap(user, token), "message", "Login successful"));
    }

    // ✅ DELETE this /me endpoint — it lives in ProfileController now
    // Keeping it here causes a duplicate mapping conflict
}