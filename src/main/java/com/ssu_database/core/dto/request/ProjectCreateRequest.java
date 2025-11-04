package com.ssu_database.core.dto.request;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import com.ssu_database.core.annotation.ValidDateRange;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ValidDateRange(startDateField = "startDate", endDateField = "endDate")
public class ProjectCreateRequest {
    @NotBlank
    private String name;

    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
}
