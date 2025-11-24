package com.ssu_database.core.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 이메일 전송 서비스 구현체
 * JavaMailSender를 사용한 이메일 전송
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${zenior.service-url}")
    private String zeniorServiceUrl;

    @Async
    @Override
    public void sendInviteEmail(String email, String inviteCode, String workspaceName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("[" + workspaceName + "] 워크스페이스 초대");

            String inviteLink = zeniorServiceUrl + "/invite?code=" + inviteCode;
            String emailBody = String.format(
                "안녕하세요!\n\n" +
                "%s 워크스페이스에 초대되었습니다.\n\n" +
                "아래 링크를 클릭하여 초대를 수락해주세요:\n" +
                "%s\n\n" +
                "초대 코드: %s\n\n" +
                "이 초대는 24시간 동안 유효합니다.\n\n" +
                "감사합니다.",
                workspaceName, inviteLink, inviteCode
            );

            message.setText(emailBody);

            mailSender.send(message);

            log.info("초대 이메일 전송 성공: email={}, workspace={}, code={}",
                     email, workspaceName, inviteCode);

        } catch (Exception e) {
            log.error("초대 이메일 전송 실패: email={}, error={}", email, e.getMessage(), e);
            throw new RuntimeException("이메일 전송에 실패했습니다.", e);
        }
    }
}

