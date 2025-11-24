package com.ssu_database.core.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;


//애플리케이션에서 발생할 수 있는 모든 비즈니스 오류를 미리 정의해 놓은 '오류사전 코드'
@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    // Common (공통)
    INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST, "C001", "잘못된 입력값입니다."),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "C002", "허용되지 않은 메서드입니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "C003", "서버 오류가 발생했습니다."),
    INVALID_TYPE_VALUE(HttpStatus.BAD_REQUEST, "C004", "잘못된 타입입니다."),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "C005", "접근 권한이 없습니다."),
    INVALID_DATE_RANGE(HttpStatus.BAD_REQUEST, "C006", "날짜 범위가 유효하지 않습니다."),
    DUPLICATE_ENTITY(HttpStatus.CONFLICT, "C007", "중복된 데이터가 존재합니다."),


    // User (사용자)
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "U001", "사용자를 찾을 수 없습니다."),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "U002", "이미 사용중인 이메일입니다."),
    DUPLICATE_COGNITO_USER_ID(HttpStatus.CONFLICT, "U003", "이미 존재하는 Cognito User ID입니다."),

    // Workspace (워크스페이스)
    WORKSPACE_NOT_FOUND(HttpStatus.NOT_FOUND, "W001", "워크스페이스를 찾을 수 없습니다."),
    WORKSPACE_ACCESS_DENIED(HttpStatus.FORBIDDEN, "W002", "워크스페이스 접근 권한이 없습니다."),
    WORKSPACE_MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "W003", "워크스페이스 멤버를 찾을 수 없습니다."),
    DUPLICATE_SUBDOMAIN(HttpStatus.CONFLICT, "W004", "이미 사용중인 서브도메인입니다."),
    WORKSPACE_PERMISSION_DENIED(HttpStatus.FORBIDDEN, "W005", "해당 작업을 수행할 권한이 없습니다. (ADMIN 이상 필요)"),

    // Project (프로젝트)
    PROJECT_NOT_FOUND(HttpStatus.NOT_FOUND, "P001", "프로젝트를 찾을 수 없습니다."),
    PROJECT_ACCESS_DENIED(HttpStatus.FORBIDDEN, "P002", "프로젝트 접근 권한이 없습니다."),
    PROJECT_MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "P003", "프로젝트 멤버를 찾을 수 없습니다."),

    // Sprint (스프린트)
    SPRINT_NOT_FOUND(HttpStatus.NOT_FOUND, "S001", "스프린트를 찾을 수 없습니다."),
    SPRINT_ALREADY_ACTIVE(HttpStatus.CONFLICT, "S002", "이미 활성화된 스프린트가 있습니다."),
    SPRINT_CANNOT_DELETE_ACTIVE(HttpStatus.BAD_REQUEST, "S003", "활성화된 스프린트는 삭제할 수 없습니다."),
    SPRINT_ALREADY_COMPLETED(HttpStatus.BAD_REQUEST, "S004", "이미 완료된 스프린트입니다."),
    SPRINT_CANNOT_MODIFY_ACTIVE(HttpStatus.BAD_REQUEST, "S005", "진행 중인 스프린트는 수정할 수 없습니다."),

    // Backlog (백로그)
    BACKLOG_NOT_FOUND(HttpStatus.NOT_FOUND, "B001", "백로그를 찾을 수 없습니다."),
    BACKLOG_ALREADY_ASSIGNED(HttpStatus.CONFLICT, "B002", "이미 스프린트에 할당된 백로그입니다."),
    BACKLOG_CANNOT_DELETE_ACTIVE(HttpStatus.BAD_REQUEST, "B003", "진행 중이거나 리뷰 중인 백로그는 삭제할 수 없습니다."),

    // Document (문서)
    DOCUMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "D001", "문서를 찾을 수 없습니다."),
    DOCUMENT_ACCESS_DENIED(HttpStatus.FORBIDDEN, "D002", "문서 접근 권한이 없습니다."),

    // Job (직무)
    JOB_NOT_FOUND(HttpStatus.NOT_FOUND, "J001", "직무를 찾을 수 없습니다."),

    // Invitation (초대)
    INVITATION_NOT_FOUND(HttpStatus.NOT_FOUND, "I001", "초대 코드가 유효하지 않거나 만료되었습니다."),
    INVITATION_EMAIL_MISMATCH(HttpStatus.FORBIDDEN, "I002", "초대받은 이메일과 로그인한 계정의 이메일이 일치하지 않습니다."),
    INVITATION_ALREADY_MEMBER(HttpStatus.CONFLICT, "I003", "이미 해당 워크스페이스의 멤버입니다.");

    private final HttpStatus status;
    private final String code;
    private final String message;
}

