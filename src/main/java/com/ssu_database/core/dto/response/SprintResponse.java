package com.ssu_database.core.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ssu_database.core.domain.Sprint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SprintResponse {
    private Long id;
    private Long projectId; // 어느 프로젝트 소속인지 ID
    private String name;
    private Integer sprintNumber;
    private String goal;
    private LocalDate startDate;
    private LocalDate endDate;
    private Sprint.SprintStatus status;
    private Byte progress;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static SprintResponse from(Sprint sprint) {
        return SprintResponse.builder()
                .id(sprint.getId())
                .projectId(sprint.getProject().getId()) // Null-safe 하려면 project null 체크 필요
                .name(sprint.getName())
                .sprintNumber(sprint.getSprintNumber())
                .goal(sprint.getGoal())
                .startDate(sprint.getStartDate())
                .endDate(sprint.getEndDate())
                .status(sprint.getStatus())
                .progress(sprint.getProgress())
                .createdAt(sprint.getCreatedAt())
                .updatedAt(sprint.getUpdatedAt())
                .build();
    }

    public static SprintResponse simpleFrom(Sprint sprint) {
        return SprintResponse.builder()
                .id(sprint.getId())
                .name(sprint.getName())
                .sprintNumber(sprint.getSprintNumber())
                .status(sprint.getStatus())
                .build();
    }
}
