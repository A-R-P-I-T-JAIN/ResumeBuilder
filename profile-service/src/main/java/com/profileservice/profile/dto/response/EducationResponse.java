package com.profileservice.profile.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for education record details.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Education record details")
public class EducationResponse {

    private UUID id;
    private UUID userId;
    private String institution;
    private String degree;
    private String specialization;
    private Double cgpa;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean currentlyStudying;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
