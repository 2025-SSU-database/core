package com.ssu_database.core.dto.request;

import com.ssu_database.core.annotation.ValidDateRange;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class SprintCreateRequest {
    @NotBlank(message = "스프린트 이름은 필수입니다.")
    private String name;

    @NotNull(message = "스프린트 번호는 필수입니다.")
    private Integer sprintNumber;

    private String goal; // 스프린트 목표 (선택)

    @NotNull(message = "시작일은 필수입니다.")
    private LocalDate startDate;

    @NotNull(message = "종료일은 필수입니다.")
    private LocalDate endDate;

}
