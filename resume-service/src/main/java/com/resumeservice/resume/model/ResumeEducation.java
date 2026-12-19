package com.resumeservice.resume.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Model representing education details in generated resume content.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeEducation {

    private String institution;
    private String degree;
    private String fieldOfStudy;
    private Double cgpa;
    private LocalDate startDate;
    private LocalDate endDate;
}
