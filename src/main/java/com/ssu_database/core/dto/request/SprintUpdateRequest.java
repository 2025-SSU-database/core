package com.ssu_database.core.dto.request;

import com.ssu_database.core.annotation.ValidDateRange;
import com.ssu_database.core.domain.Sprint;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ValidDateRange(startDateField = "startDate", endDateField = "endDate")
public class SprintUpdateRequest {
    private String name;

    private String goal;

    private LocalDate startDate;

    private LocalDate endDate;

    private Sprint.SprintStatus status;

    private Byte progress;
}
