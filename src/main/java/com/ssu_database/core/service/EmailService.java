package com.ssu_database.core.service;

import org.springframework.scheduling.annotation.Async;

/**
 * 이메일 전송 서비스 인터페이스
 * 실제 구현은 추후 추가 (예: AWS SES, SendGrid 등)
 */
public interface EmailService {

    /**
     * 초대 이메일 전송
     * @param email 수신자 이메일
     * @param inviteCode 초대 코드
     * @param workspaceName 워크스페이스 이름
     */
    @Async
    void sendInviteEmail(String email, String inviteCode, String workspaceName);
}

