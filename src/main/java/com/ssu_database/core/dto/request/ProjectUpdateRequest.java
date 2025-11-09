package com.ssu_database.core.dto.request;

import com.ssu_database.core.domain.Project;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import com.ssu_database.core.annotation.ValidDateRange;

@Getter
@AllArgsConstructor
@Builder
@NoArgsConstructor
@ValidDateRange(startDateField = "startDate", endDateField = "endDate")
public class ProjectUpdateRequest {
    @NotBlank
    private String name;

    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private Project.ProjectStatus status;
}