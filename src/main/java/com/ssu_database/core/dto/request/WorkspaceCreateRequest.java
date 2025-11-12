package com.ssu_database.core.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkspaceCreateRequest {

    @NotBlank(message = "워크스페이스 이름은 필수입니다")
    @Size(min = 2, max = 100, message = "워크스페이스 이름은 2자 이상 100자 이하여야 합니다")
    private String name;
}

