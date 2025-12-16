package com.ssu_database.core.dto.request;
import com.ssu_database.core.annotation.ValidDateRange;
import com.ssu_database.core.domain.Backlog;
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
public class BacklogUpdateRequest {

    private String title;

    private String description;

    private Integer priority;

    private Backlog.BacklogStatus status;

    private LocalDate startDate; // 시작 날짜

    private LocalDate endDate; // 종료 날짜

    /**
     * 스프린트 할당/해제를 위한 필드
     * - null: 스프린트 변경 안 함
     * - 0: 스프린트 할당 해제 (assignedSprint를 null로)
     * - 양수: 해당 스프린트 ID로 할당
     */
    private Long sprintId;

}
