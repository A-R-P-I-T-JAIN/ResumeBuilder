package com.resumeservice.resume.dto.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO representing education details.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EducationDto {

    private UUID id;
    private String institution;
    private String degree;
    private String specialization;
    private Double cgpa;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean currentlyStudying;
}
