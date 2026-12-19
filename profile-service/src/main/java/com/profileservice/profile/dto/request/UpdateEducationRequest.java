package com.profileservice.profile.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Request DTO for partial education updates (PATCH).
 * All fields are optional — only non-null fields will be updated.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for updating an education record. All fields are optional.")
public class UpdateEducationRequest {

    @Schema(description = "Name of the educational institution", example = "Indian Institute of Technology, Delhi")
    private String institution;

    @Schema(description = "Degree obtained or pursuing", example = "Bachelor of Technology")
    private String degree;

    @Schema(description = "Specialization or major", example = "Computer Science and Engineering")
    private String specialization;

    @DecimalMin(value = "0.0", message = "CGPA must be at least 0")
    @DecimalMax(value = "10.0", message = "CGPA must not exceed 10")
    @Schema(description = "CGPA on a 10-point scale", example = "9.1")
    private Double cgpa;

    @Schema(description = "Start date of the program", example = "2020-08-01")
    private LocalDate startDate;

    @Schema(description = "End date of the program", example = "2024-05-31")
    private LocalDate endDate;

    @Schema(description = "Whether currently studying here", example = "false")
    private Boolean currentlyStudying;
}
