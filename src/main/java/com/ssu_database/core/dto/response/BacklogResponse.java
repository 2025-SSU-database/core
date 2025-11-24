package com.ssu_database.core.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ssu_database.core.domain.Backlog;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BacklogResponse {

    private Long id;
    private Long projectId;
    private Long sprintId;
    private UserResponse createdBy; // UserResponse.simpleFrom() 사용
    private String title;
    private String description;
    private Integer priority;
    private LocalDate startDate;
    private LocalDate endDate;
    private Backlog.BacklogStatus status;
    private List<UserResponse> assignees; // 담당자 목록
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static BacklogResponse from(Backlog backlog) {
        return BacklogResponse.builder()
                .id(backlog.getId())
                .projectId(backlog.getProject().getId())
                .sprintId(backlog.getAssignedSprint() != null ? backlog.getAssignedSprint().getId() : null)
                .createdBy(UserResponse.simpleFrom(backlog.getCreatedBy()))
                .title(backlog.getTitle())
                .description(backlog.getDescription())
                .priority(backlog.getPriority())
                .startDate(backlog.getStartDate())
                .endDate(backlog.getEndDate())
                .status(backlog.getStatus())
                .assignees(backlog.getAssigneeUsers().stream()
                        .map(UserResponse::simpleFrom)
                        .toList())
                .createdAt(backlog.getCreatedAt())
                .updatedAt(backlog.getUpdatedAt())
                .build();
    }

    public static BacklogResponse simpleFrom(Backlog backlog) {
        return BacklogResponse.builder()
                .id(backlog.getId())
                .title(backlog.getTitle())
                .status(backlog.getStatus())
                .priority(backlog.getPriority())
                .build();
    }
}
