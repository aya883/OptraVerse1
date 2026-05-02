package tn.enicarthage.optraverse.authAndUser.controller;

import tn.enicarthage.optraverse.authAndUser.dto.UserResponse;
import tn.enicarthage.optraverse.authAndUser.entities.Role;
import tn.enicarthage.optraverse.authAndUser.entities.User;
import tn.enicarthage.optraverse.authAndUser.repository.UserRepository;
import tn.enicarthage.optraverse.authAndUser.security.JwtUtil;
import tn.enicarthage.optraverse.authAndUser.util.FileStorageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final FileStorageUtil fileStorageUtil;

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> register(
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String prenom,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String cin,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) String website,
            @RequestParam(required = false) MultipartFile resume,
            @RequestParam(value = "company_logo", required = false) MultipartFile companyLogo
    ) {
        if (userRepository.findByEmail(email).isPresent()) {
            return ResponseEntity.badRequest().body("Email already exists");
        }

        Role userRole = Role.JOB_SEEKER;
        if ("recruiter".equalsIgnoreCase(role) || "RECRUITER".equals(role)) {
            userRole = Role.RECRUITER;
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(userRole);
        user.setEmailVerified(true);
        user.setName(name);
        user.setPrenom(prenom);
        user.setPhone(phone);
        user.setCin(cin);
        user.setAddress(address);
        user.setCompany(company);
        user.setPosition(position);
        user.setIndustry(industry);
        user.setWebsite(website);

        try {
            if (resume != null && !resume.isEmpty()) {
                user.setResume(fileStorageUtil.saveFile(resume, "resumes"));
            }
            if (companyLogo != null && !companyLogo.isEmpty()) {
                user.setCompanyLogo(fileStorageUtil.saveFile(companyLogo, "logos"));
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("File upload failed: " + e.getMessage());
        }

        userRepository.save(user);
        String token = jwtUtil.generateToken(user);
        return ResponseEntity.ok(Map.of("token", token, "user", UserResponse.from(user)));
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
        return ResponseEntity.ok(Map.of("token", token, "user", UserResponse.from(user)));
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof User)) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        User user = (User) authentication.getPrincipal();
        // Reload from DB to get latest data
        return userRepository.findByEmail(user.getEmail())
                .map(u -> ResponseEntity.ok(UserResponse.from(u)))
                .orElse(ResponseEntity.status(404).build());
    }

    @PutMapping(value = "/profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateProfile(
            Authentication authentication,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String prenom,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String cin,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) String website,
            @RequestParam(required = false) MultipartFile profilePicture,
            @RequestParam(required = false) MultipartFile resume
    ) {
        if (authentication == null || !(authentication.getPrincipal() instanceof User)) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        User principal = (User) authentication.getPrincipal();
        User user = userRepository.findByEmail(principal.getEmail()).orElse(null);
        if (user == null) return ResponseEntity.status(404).body("User not found");

        if (name != null) user.setName(name);
        if (prenom != null) user.setPrenom(prenom);
        if (phone != null) user.setPhone(phone);
        if (cin != null) user.setCin(cin);
        if (address != null) user.setAddress(address);
        if (company != null) user.setCompany(company);
        if (position != null) user.setPosition(position);
        if (industry != null) user.setIndustry(industry);
        if (website != null) user.setWebsite(website);

        try {
            if (profilePicture != null && !profilePicture.isEmpty()) {
                user.setProfilePicture(fileStorageUtil.saveFile(profilePicture, "avatars"));
            }
            if (resume != null && !resume.isEmpty()) {
                user.setResume(fileStorageUtil.saveFile(resume, "resumes"));
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("File upload failed: " + e.getMessage());
        }

        userRepository.save(user);
        return ResponseEntity.ok(UserResponse.from(user));
    }
}
