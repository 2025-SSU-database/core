package com.ssu_database.core.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ssu_database.core.domain.Document;
import com.ssu_database.core.domain.DocumentParticipant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DocumentResponse {

    private String id;
    private Long projectId;
    private String url; // S3 URL (백업용)
    private String content; // 문서 내용
    private Integer status;
    private List<UserResponse> participants;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DocumentResponse from(Document document, Long projectId) {
        List<UserResponse> participantUsers = document.getParticipants().stream()
                .map(DocumentParticipant::getUser)
                .map(UserResponse::simpleFrom)
                .collect(Collectors.toList());

        return DocumentResponse.builder()
                .id(document.getId())
                .projectId(projectId)
                .url(document.getUrl())
                .content(document.getContent())
                .status(document.getStatus())
                .participants(participantUsers)
                .createdAt(document.getCreatedAt())
                .updatedAt(document.getUpdatedAt())
                .build();
    }

    public static DocumentResponse simpleFrom(Document document, Long projectId) {
        return DocumentResponse.builder()
                .id(document.getId())
                .projectId(projectId)
                .url(document.getUrl())
                .content(document.getContent())
                .status(document.getStatus())
                .build();
    }
}

