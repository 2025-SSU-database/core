package com.ssu_database.core.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * S3 파일 저장 서비스 구현체
 * 
 * TODO: AWS S3 SDK 추가 필요
 * - build.gradle에 다음 의존성 추가:
 *   implementation 'software.amazon.awssdk:s3:2.20.0'
 * 
 * TODO: S3 설정 추가 필요
 * - application.yml에 S3 버킷명, 리전 등 설정 추가
 */
@Slf4j
@Service
public class S3ServiceImpl implements S3Service {

    @Value("${aws.s3.bucket-name:documents}")
    private String bucketName;

    @Value("${aws.s3.region:ap-northeast-2}")
    private String region;

    @Override
    public String createEmptyDocument(String documentId) {
        log.info("S3에 빈 문서 생성: documentId={}", documentId);
        
        // TODO: AWS S3 SDK를 사용하여 빈 파일 생성
        // 예시:
        // S3Client s3Client = S3Client.builder()
        //     .region(Region.of(region))
        //     .build();
        // 
        // String key = "documents/" + documentId;
        // PutObjectRequest putRequest = PutObjectRequest.builder()
        //     .bucket(bucketName)
        //     .key(key)
        //     .contentType("application/json")
        //     .build();
        // 
        // s3Client.putObject(putRequest, RequestBody.fromString("{}"));
        // 
        // return String.format("https://%s.s3.%s.amazonaws.com/%s", bucketName, region, key);
        
        // 임시로 로컬 URL 반환 (실제 구현 시 제거)
        String tempUrl = String.format("https://%s.s3.%s.amazonaws.com/documents/%s", bucketName, region, documentId);
        log.warn("S3 서비스 미구현: 임시 URL 반환 - {}", tempUrl);
        return tempUrl;
    }

    @Override
    public String uploadDocument(String documentId, String content) {
        log.info("S3에 문서 업로드: documentId={}", documentId);
        
        // TODO: AWS S3 SDK를 사용하여 문서 업로드
        // createEmptyDocument와 유사하지만 content를 업로드
        
        String tempUrl = String.format("https://%s.s3.%s.amazonaws.com/documents/%s", bucketName, region, documentId);
        log.warn("S3 서비스 미구현: 임시 URL 반환 - {}", tempUrl);
        return tempUrl;
    }

    @Override
    public void deleteDocument(String documentId) {
        log.info("S3에서 문서 삭제: documentId={}", documentId);
        
        // TODO: AWS S3 SDK를 사용하여 문서 삭제
        // 예시:
        // S3Client s3Client = S3Client.builder()
        //     .region(Region.of(region))
        //     .build();
        // 
        // String key = "documents/" + documentId;
        // DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
        //     .bucket(bucketName)
        //     .key(key)
        //     .build();
        // 
        // s3Client.deleteObject(deleteRequest);
        
        log.warn("S3 서비스 미구현: 문서 삭제 스킵 - documentId={}", documentId);
    }
}

