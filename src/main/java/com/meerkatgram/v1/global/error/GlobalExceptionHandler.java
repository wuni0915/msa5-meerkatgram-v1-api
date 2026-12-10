package com.meerkatgram.v1.global.error;

import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MultipartException;

@Slf4j
@RestControllerAdvice
//스프링 부트가 자동으로 글로벌 익셉션 핸들러라고 인식한다.
public class GlobalExceptionHandler {
    //없는 게시물에 대한 익셉션 처리를 만듦
    @ExceptionHandler(
        BusinessException.class
    )
    public ResponseEntity<GlobalResponseDTO<Void>> handle(BusinessException e){
        /**
         * meerkatgram 커스텀 예외 처리
         * @param e BusinessException
         * @return 응답
         */
        //서버의 문제 (5XX)는 운영 설정의 로그에 남겨야 한다.
        if(e.getCustomErrorCode().getHttpStatus().is5xxServerError()){
            log.error(e.getMessage());
        }else {
            log.debug(e.getMessage(), e);
        }

        return ResponseEntity
            .status(e.getCustomErrorCode().getHttpStatus())
            .body(GlobalResponseDTO.error(e.getCustomErrorCode()));
    }
    //------------------------------
    // 유효성 관련 핸들링
    //------------------------------
    // 자바나 스프링이 만들어준건 밑에
    @ExceptionHandler({
        MethodArgumentNotValidException.class,
        //RequestBody DTO객체 내에서 유효성 체크 예외가 발생했을때 사용
        HandlerMethodValidationException.class,
        //@PathVariable @RequestParam에서 선언한 제약조건들을 위반했을 때 사용 Min,
        HttpMessageNotReadableException.class,
        //@Request Body가 없거나 JSON형식이 잘못되었을 때 사용
        MultipartException.class,
        //형식이 잘못된 multipart 요청에서 사용
        org.apache.tomcat.util.http.InvalidParameterException.class,
        //인코딩이 깨졌거나, 파라미터의 개수 초과
        MethodArgumentTypeMismatchException.class //컨트롤러 메소드의 파라미터에 전달된 값이 기대하는 타입으로 변환하지 못할 경우 발생하는 에러
    })
    // 여러개의 익셉션 객체들을 어떻게 정의 하는가
    // 스프링이 만들어둔 예외 클래스임
    public ResponseEntity<GlobalResponseDTO<Void>> handle(Exception e){
        log.debug(CustomErrorCode.INVALID_PARAMETER_ERROR.name(), e);
    // 이넘 객체의 상수명을 이름으로서 반환함 ""붙여져나옴
        return ResponseEntity
            .status(CustomErrorCode.INVALID_PARAMETER_ERROR.getHttpStatus())
            .body(GlobalResponseDTO.error(CustomErrorCode.INVALID_PARAMETER_ERROR));
    }
//최상위 예외 객체인 exception으로 받아올거임
    //다형성을 이용 Exception으로 업캐스팅하는것. 그래서 자식쪽 메서드는 다룰수 없음

    //모든 익셉션은 얘한테 다 걸림
    @ExceptionHandler(Exception.class)
    public ResponseEntity<GlobalResponseDTO<Void>> otherHandler(Exception e){
        log.error(e.getMessage(), e);

        return ResponseEntity
            .status(CustomErrorCode.SYSTEM_ERROR.getHttpStatus())
            .body(GlobalResponseDTO.error(CustomErrorCode.SYSTEM_ERROR));
    }
}
