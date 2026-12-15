package com.meerkatgram.v1.global.security.jwt.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties (prefix = "jwt")
// jwt인 이유. yaml에 설정한 최상위가 jwt 그 밑들이 필드임.
public record JwtProperties(
    String issuer,
    String type,
    int accessTokenExpiry,
    int refreshTokenExpiry,
    String headerKey,
    String schema,
    String secret
    ) {
}
