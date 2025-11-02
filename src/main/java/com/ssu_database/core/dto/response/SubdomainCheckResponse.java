package com.ssu_database.core.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubdomainCheckResponse {

    private boolean available;
    private String subdomain;
    private String message;

    public static SubdomainCheckResponse available(String subdomain) {
        return SubdomainCheckResponse.builder()
                .available(true)
                .subdomain(subdomain)
                .message("사용 가능한 서브도메인입니다")
                .build();
    }

    public static SubdomainCheckResponse unavailable(String subdomain) {
        return SubdomainCheckResponse.builder()
                .available(false)
                .subdomain(subdomain)
                .message("이미 사용중인 서브도메인입니다")
                .build();
    }
}

