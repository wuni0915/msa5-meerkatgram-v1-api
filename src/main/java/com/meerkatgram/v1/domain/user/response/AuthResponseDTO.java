package com.meerkatgram.v1.domain.user.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.meerkatgram.v1.domain.user.entity.User;

public record AuthResponseDTO(
    UserResponseDTO user,
    String accessToken,
    @JsonIgnore // JSON으로 직렬화(Serialization)
    String refreshToken
) {
    public static AuthResponseDTO from(User user, String accessToken, String refreshToken){
        return new AuthResponseDTO(
            UserResponseDTO.from(user),
            accessToken,
            refreshToken
        );
    }
}
