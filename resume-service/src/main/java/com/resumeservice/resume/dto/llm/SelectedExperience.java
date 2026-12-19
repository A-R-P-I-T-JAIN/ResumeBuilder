package com.resumeservice.resume.dto.llm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * DTO representing selected professional experience details inside ResumeContent.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SelectedExperience {

    private String company;
    private String role;
    private String overview;
    private List<String> selectedHighlights;
}
