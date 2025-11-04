package com.ssu_database.core.dto.response;

import com.ssu_database.core.domain.Project;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
public class ProjectResponse {
    private Long id;
    private String name;
    private String description;
    private String status;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime createdAt;

    // Product Owner의 간단한 정보를 포함할 수 있습니다.
    private UserResponse productOwner;

    public static ProjectResponse from(Project project) {
        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .status(project.getStatus().name()) // Enum은 .name()으로 문자열 변환
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .createdAt(project.getCreatedAt())
                .productOwner(UserResponse.simpleFrom(project.getProductOwner()))
                .build();
    }
}
