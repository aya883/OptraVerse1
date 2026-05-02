package tn.enicarthage.optraverse.authAndUser.dto;

import lombok.*;
import tn.enicarthage.optraverse.authAndUser.entities.User;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String email;
    private String role;
    private String name;
    private String prenom;
    private String phone;
    private String cin;
    private String address;
    private String profilePicture;
    private String resume;
    private String company;
    private String position;
    private String industry;
    private String website;
    private String companyLogo;
    private LocalDateTime createdAt;

    public static UserResponse from(User u) {
        return UserResponse.builder()
                .id(u.getId())
                .email(u.getEmail())
                .role(u.getRole() != null ? u.getRole().name() : null)
                .name(u.getName())
                .prenom(u.getPrenom())
                .phone(u.getPhone())
                .cin(u.getCin())
                .address(u.getAddress())
                .profilePicture(u.getProfilePicture())
                .resume(u.getResume())
                .company(u.getCompany())
                .position(u.getPosition())
                .industry(u.getIndustry())
                .website(u.getWebsite())
                .companyLogo(u.getCompanyLogo())
                .createdAt(u.getCreatedAt())
                .build();
    }
}
