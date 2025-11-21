package com.ssu_database.core.controller;

import com.ssu_database.core.dto.request.InvitationAcceptRequest;
import com.ssu_database.core.dto.request.InvitationSendRequest;
import com.ssu_database.core.dto.response.InvitationVerifyResponse;
import com.ssu_database.core.service.InvitationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/invitations")
@RequiredArgsConstructor
@Tag(name = "Invitation", description = "워크스페이스 초대 API")
public class InvitationController {

    private final InvitationService invitationService;

    /**
     * 워크스페이스 초대 전송
     */
    @Operation(summary = "워크스페이스 초대 전송", description = "이메일로 워크스페이스 초대를 전송합니다.")
    @PostMapping("/send")
    public ResponseEntity<Map<String, String>> sendInvitation(
            @Valid @RequestBody InvitationSendRequest request,
            Authentication authentication
    ) {
        String cognitoUserId = authentication.getName();
        log.info("초대 전송 API 호출: cognitoUserId={}, request={}", cognitoUserId, request);

        String inviteCode = invitationService.sendInvitation(
                cognitoUserId,
                request.getWorkspaceId(),
                request.getEmail()
        );

        return ResponseEntity.ok(Map.of(
                "inviteCode", inviteCode,
                "message", "초대가 전송되었습니다."
        ));
    }

    /**
     * 초대 코드 검증
     */
    @Operation(summary = "초대 코드 검증", description = "초대 코드의 유효성을 검증하고 초대 정보를 반환합니다.")
    @GetMapping("/verify")
    public ResponseEntity<InvitationVerifyResponse> verifyInvitation(
            @RequestParam String code
    ) {
        log.info("초대 코드 검증 API 호출: code={}", code);
        InvitationVerifyResponse response = invitationService.verifyCode(code);
        return ResponseEntity.ok(response);
    }

    /**
     * 초대 수락
     */
    @Operation(summary = "초대 수락", description = "워크스페이스 초대를 수락하고 멤버로 등록합니다.")
    @PostMapping("/accept")
    public ResponseEntity<Map<String, String>> acceptInvitation(
            @Valid @RequestBody InvitationAcceptRequest request,
            Authentication authentication
    ) {
        String cognitoUserId = authentication.getName();
        log.info("초대 수락 API 호출: cognitoUserId={}, code={}", cognitoUserId, request.getCode());

        invitationService.acceptInvitation(cognitoUserId, request.getCode());

        return ResponseEntity.ok(Map.of(
                "message", "초대를 수락했습니다."
        ));
    }
}

