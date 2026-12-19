package com.resumeservice.resume.dto.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO representing a career achievement.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AchievementDto {

    private UUID id;
    private String title;
    private String description;
    private String issuer;
    private String type;
    private LocalDate achievementDate;
    private String credentialUrl;
    private Boolean isPinned;
}
