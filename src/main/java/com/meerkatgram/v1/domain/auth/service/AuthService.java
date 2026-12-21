package com.meerkatgram.v1.domain.auth.service;

import com.meerkatgram.v1.domain.auth.request.LoginRequestDTO;
import com.meerkatgram.v1.domain.user.entity.User;
import com.meerkatgram.v1.domain.user.mapper.UserMapper;
import com.meerkatgram.v1.domain.user.response.AuthResponseDTO;
import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.security.jwt.JwtPayloadDTO;
import com.meerkatgram.v1.global.security.jwt.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    //익셉션(최상위 )이 발생하면 롤백하겠다. 만약 비지니스로 하면 비지니스 익셉션 발생했을때만ㅇㅇ
    @Transactional(rollbackFor = Exception.class)
    public AuthResponseDTO login(LoginRequestDTO loginRequestDTO){
        //이메일로 유저 정보를 획등 & 가입 여부 체크
        User user = userMapper.findByEmail(loginRequestDTO.email())
            .orElseThrow(()-> new BusinessException(CustomErrorCode.LOGIN_FAILED_ERROR, "아이디와 비밀번호를 확인 해주세요."));
        //탈퇴 여부 확인
        if(user.getIsWithdraw()){
            throw new BusinessException(CustomErrorCode.LOGIN_FAILED_ERROR, "탈퇴한 회원입니다.");
        }
        // 비밀번호 체크
        if(!passwordEncoder.matches(loginRequestDTO.password(), user.getPassword())){
            throw new BusinessException(CustomErrorCode.LOGIN_FAILED_ERROR,"아이디와 비밀번호를 확인해주세요");
        }
        //토큰 생성
        String accessToken = jwtProvider.generateAccessToken(user.getId(), user.getRole());
        String refreshToken = jwtProvider.generateRefreshToken(user.getId(), user.getRole());

        // 리프레시 토큰 DB 저장
        userMapper.updateRefreshToken(user.getId(), refreshToken);

        //컨트롤러에 유저 정보와 토큰 반환
        return AuthResponseDTO.from(user, accessToken, refreshToken);
    }
    @Transactional(rollbackFor = Exception.class)
    public AuthResponseDTO reissue(String refreshToken){
        //리프레시 토큰 검증 및 클레임 추출
        JwtPayloadDTO jwtPayloadDTO = jwtProvider.extractRefreshTokenClaims(refreshToken);

        // 유저 획득 및 가입여부 확인
        User user = userMapper.findById(jwtPayloadDTO.userId())
        //옵셔널로 인한 널체크 반드시해라라는 뜻 빨간밑줄 리턴타입 다름
        .orElseThrow( () -> new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "유효하지 않은 회원의 토큰입니다."));

        //탈퇴 여부 확인
        if(user.getIsWithdraw()){
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "탈퇴한 회원입니다.");
        }

        //비로그인 상태 확인
        //로그아웃 상태인데 리프레쉬 토큰을 가져와서 액세스토큰 발급 요청을 하는건 거부해야됨.
        if(user.getRefreshToken() == null ){
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "비로그인 상태입니다.");
        }

        // 리프레시 토큰 일치 확인
        if(!refreshToken.equals(user.getRefreshToken())){
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "토큰 불일치입니다.");
        }

        //토큰 생성
        String newAccessToken = jwtProvider.generateAccessToken(user.getId(), user.getRole());
        String newRefreshToken = jwtProvider.generateRefreshToken(user.getId(), user.getRole());

        //리프레시 토큰 교체 (기존 토큰과 일치할 때만 갱신 -> 같은 토큰으로 먼저 처리된 요청이 있으면 0행)
        if(userMapper.rotateRefreshToken(user.getId(), refreshToken, newRefreshToken) == 0){
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "이미 사용한 토큰입니다.");
        }

        //인증 정보 생성
        return AuthResponseDTO.from(user, newAccessToken, newRefreshToken);
    }
}