package com.meerkatgram.v1.global.security.jwt;

import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.security.constant.RolePolicy;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import com.meerkatgram.v1.global.security.jwt.constant.TokenType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

// jwt와 관련된 토큰을 발급하는 로직을 여기에
@Component //클래스 자체를 빈으로 등록하여 관리해달라 @Bean이라는 어노테이션을 가진 메서드가 없음
public class JwtProvider {
    private final String TOKEN_TYPE_CLAIM = "token-type";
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
        return this.generateToken(userId, role, TokenType.ACCESS, jwtProperties.accessTokenExpiry());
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

    // 실질적인 로직, ...  모듈화 해둔거임
    private String generateToken(long userId, RolePolicy role, TokenType tokenType, int expiry){
        Date now = new Date();

        return Jwts.builder()
            .header() //헤더를 셋팅하겠다.
            .type(jwtProperties.type())//토큰 유형
            .and() // 여기까지 헤더 세팅, 이 이후로는 패이로드 설정
            .id(UUID.randomUUID().toString()) //payload.jti 토큰 식별 키임. 한유저에 대해 여러개의 토큰이 생성 될 수 있음. payload.jti설정 (토큰의 고유한 id)
            .subject(String.valueOf(userId)) //payload.sub 설정 (유저를 특정 할 수 있는 값)
            .issuer(jwtProperties.issuer()) //payload.iss 설정 (토큰 발급자)
            .issuedAt(now) //payload.iat 설정(토큰 발급 시간)
            .expiration(new Date(now.getTime() + expiry)) // payload.exp (토큰 완료 시간)
            .claim("role", role) //payload.role 설정(유저 권한)
            .claim(TOKEN_TYPE_CLAIM, tokenType) //payload.token-type 설정(토큰 유형)
            .signWith(this.secretKey) //시그니쳐 설정
            .compact()
            ;
        //이 클래임 외부에 바로 노출 되기때문에 민감 정보 절대 넣으면 안됨
    }
    /**
     * Access Token을 검증하고 Claims 추출
     */
    public JwtPayloadDTO extractAccessTokenClaims(String token) {
        return this.extractClaims(token, TokenType.ACCESS);
    }

    /**
     * Refresh Token을 검증하고 Claims 추출
     */
    public JwtPayloadDTO extractRefreshTokenClaims(String token) {
        return this.extractClaims(token, TokenType.REFRESH);
    }

    /**
     * 서명과 만료 시간을 확인한 뒤 용도까지 확인
     *   - 하나라도 맞지 않으면 토큰 오류(`E04`)
     *   - 예외에 적은 문장은 로그용이며 응답에는 담지 않음
     */
    private JwtPayloadDTO extractClaims(String token, TokenType expectedType) {
        try {
            Claims claims = Jwts.parser() // JWT를 파싱하기 위한 준비
                .verifyWith(this.secretKey) // JWT의 시그니처를 암호화 할 때 사용한 시크릿 키를 설정
                .build()
                .parseSignedClaims(token) // 토큰 위변조 검증 & 클레임들을 추출해서 저장
                .getPayload()
                ;

            // 토큰 용도 확인
            if(!expectedType.name().equals(claims.get(TOKEN_TYPE_CLAIM, String.class))) {
                throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "토큰 종류가 맞지 않습니다.");
            }

            return JwtPayloadDTO.builder()
                .userId(Long.parseLong(claims.getSubject()))
                .role(claims.get("role", String.class))
                .build();

        } catch (ExpiredJwtException e) {
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "토큰이 만료됐습니다.");
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "토큰 검증에 실패했습니다.");
        }
    }
}
