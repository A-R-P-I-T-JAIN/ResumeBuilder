package com.resumeservice.resume.dto.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * DTO representing professional experience details.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExperienceDto {

    private UUID id;
    private String company;
    private String role;
    private String employmentType;
    private String location;
    private String companyWebsite;
    private String overview;
    private Boolean currentlyWorking;
    private Boolean isPinned;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<ExperienceHighlightDto> highlights;
    private List<ExperienceSkillDto> skills;
}
