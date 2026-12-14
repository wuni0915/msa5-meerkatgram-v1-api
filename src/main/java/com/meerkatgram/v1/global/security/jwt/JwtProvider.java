package com.meerkatgram.v1.global.security.jwt;

import com.meerkatgram.v1.global.security.constant.RolePolicy;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import com.meerkatgram.v1.global.security.jwt.constant.TokenType;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;

// jwt와 관련된 토큰을 발급하는 로직을 여기에
@Component //클래스 자체를 빈으로 등록하여 관리해달라 @Bean이라는 어노테이션을 가진 메서드가 없음
public class JwtProvider {
    private final JwtProperties jwtProperties;
    private final SecretKey secretKey;
    //시크릿키를 이용하여 암호화 하는것을 다룰거임..? 이건 주입이 아닌 직접 설정

    public JwtProvider(JwtProperties jwtProperties){
        this.jwtProperties = jwtProperties;
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtProperties.secret()));

    }

    /**
     *
     * api 요청에서 사용하는 Access Token 작성
     * @param userId 유저pk
     * @param role 유저 권한
     * @return 생성 된 Access Token
     * */
    public String generateAccessToken(long userId, RolePolicy role){
        return "";
    }
     /**
     * Access Token을 재발급 받을 때 사용하는 Refresh Token 생성
     *
     * @param userId 유저pk
     * @param role 유저 권한
     * @return 생성 된 RefreshToken
     * */

    public String generateRefreshToken(long userId, RolePolicy role){
        return this.generateToken(userId, role, TokenType.REFRESH, jwtProperties.refreshTokenExpiry());
    }
    private String generateToken(long userId, RolePolicy role, TokenType tokenType, int expiry){
        return "";
    }
}
