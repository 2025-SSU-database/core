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

    @NotBlank(message = "서브도메인은 필수입니다")
    @Size(min = 3, max = 50, message = "서브도메인은 3자 이상 50자 이하여야 합니다")
    @Pattern(regexp = "^[a-z0-9-]+$", message = "서브도메인은 소문자, 숫자, 하이픈(-)만 사용 가능합니다")
    private String subdomain;
}

