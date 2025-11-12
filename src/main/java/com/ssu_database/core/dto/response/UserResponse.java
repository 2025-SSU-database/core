package com.ssu_database.core.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ssu_database.core.domain.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponse {

    private Long id;
    private String email;
    private String name;
    private String cognitoUserId;
    private String subdomain;
    private String avatarUrl;
    private String preferredLanguage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


    public static UserResponse from(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .cognitoUserId(user.getCognitoUserId())
                .subdomain(user.getSubdomain())
                .avatarUrl(user.getAvatarUrl())
                .preferredLanguage(user.getPreferredLanguage())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    public static UserResponse simpleFrom(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .subdomain(user.getSubdomain())
                .avatarUrl(user.getAvatarUrl())
                .preferredLanguage(user.getPreferredLanguage())
                .build();
    }

}

