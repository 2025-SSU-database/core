package com.ssu_database.core.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BacklogCreateRequest {

    private Long sprintId; // optional: 스프린트 ID가 있으면 해당 스프린트에 할당

    @NotBlank(message = "백로그 제목은 필수입니다.")
    private String title;

    @NotBlank(message = "백로그 설명은 필수입니다.")
    private String description;

    private Integer priority; // 우선순위 (선택)

}
