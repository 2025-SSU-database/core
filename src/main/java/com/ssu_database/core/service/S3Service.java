package com.ssu_database.core.service;

/**
 * S3 파일 저장 서비스 인터페이스
 * 실시간 공동작업을 위해 문서를 S3에 저장하고 URL을 반환합니다.
 */
public interface S3Service {
    /**
     * 빈 문서 파일을 S3에 생성하고 URL을 반환합니다.
     * 
     * @param documentId 문서 ID (파일명으로 사용)
     * @return S3 URL
     */
    String createEmptyDocument(String documentId);

    /**
     * 문서 파일을 S3에 업로드하고 URL을 반환합니다.
     * 
     * @param documentId 문서 ID
     * @param content 문서 내용
     * @return S3 URL
     */
    String uploadDocument(String documentId, String content);

    /**
     * S3에서 문서를 삭제합니다.
     * 
     * @param documentId 문서 ID
     */
    void deleteDocument(String documentId);
}

