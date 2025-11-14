package com.ssu_database.core.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 문서 내용 업데이트 요청
 * 실시간 공동작업을 위한 문서 내용 변경사항
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentContentUpdateRequest {
    private String content; // 문서 내용
}

