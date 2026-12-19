package com.resumeservice.resume.dto.llm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * DTO representing selected achievement details inside ResumeContent.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SelectedAchievement {

    private String title;
    private String description;
    private String issuer;
    private LocalDate achievementDate;
}
