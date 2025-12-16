package com.ssu_database.core.dto.request;

import com.ssu_database.core.annotation.ValidDateRange;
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
public class BacklogCreateRequest {

    private Long sprintId; // optional: 스프린트 ID가 있으면 해당 스프린트에 할당

    @NotBlank(message = "백로그 제목은 필수입니다.")
    private String title;

    @NotBlank(message = "백로그 설명은 필수입니다.")
    private String description;

    private Integer priority; // 우선순위 (선택)

    private LocalDate startDate; // 시작 날짜 (선택)

    private LocalDate endDate; // 종료 날짜 (선택)

}
