package com.ssu_database.core.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BacklogAssigneeRequest {

    @NotNull(message = "담당자 ID 목록은 필수입니다.")
    private List<Long> userIds; // 담당자로 추가할 User ID 목록

}

