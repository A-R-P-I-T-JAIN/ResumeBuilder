package com.profileservice.profile.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Request DTO for creating an education record.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for creating an education record")
public class CreateEducationRequest {

    @NotBlank(message = "Institution is required")
    @Schema(description = "Name of the educational institution", example = "Indian Institute of Technology, Delhi")
    private String institution;

    @NotBlank(message = "Degree is required")
    @Schema(description = "Degree obtained or pursuing", example = "Bachelor of Technology")
    private String degree;

    @Schema(description = "Specialization or major", example = "Computer Science and Engineering")
    private String specialization;

    @DecimalMin(value = "0.0", message = "CGPA must be at least 0")
    @DecimalMax(value = "10.0", message = "CGPA must not exceed 10")
    @Schema(description = "CGPA on a 10-point scale", example = "8.75")
    private Double cgpa;

    @Schema(description = "Start date of the program", example = "2020-08-01")
    private LocalDate startDate;

    @Schema(description = "End date of the program", example = "2024-05-31")
    private LocalDate endDate;

    @Schema(description = "Whether currently studying here", example = "false")
    private Boolean currentlyStudying;
}
