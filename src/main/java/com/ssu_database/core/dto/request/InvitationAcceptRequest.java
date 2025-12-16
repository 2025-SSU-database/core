package com.ssu_database.core.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class InvitationAcceptRequest {

    @NotBlank(message = "초대 코드는 필수입니다.")
    private String code;
}

