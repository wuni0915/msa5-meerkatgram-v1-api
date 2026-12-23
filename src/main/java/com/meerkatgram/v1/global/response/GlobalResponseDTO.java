package com.meerkatgram.v1.global.response;

import com.meerkatgram.v1.global.error.constant.CustomErrorCode;

// 공통 레스폰스 규격 만들기
public record GlobalResponseDTO<T>(
    String code,
    String message,
    T payload
//  외부에서 데이터타입 받기
    //페이로드에 담기는건 어떤 요청이 왔느냐에 따라 매번 달라짐
    //레코드 컴포넌트(record component)
) {
    private static final String SUCCESS_CODE = "00";
    private static final String SUCCESS_MESSAGE = "SUCCESS";
    //정적 팩토리 메소드
    public static <T> GlobalResponseDTO<T> success(T payload){
        return new GlobalResponseDTO<>(SUCCESS_CODE, SUCCESS_MESSAGE, payload);
    }
    //정적 메소드는 인스턴스화 하지 않더라도 바로 쓸 수 있는 메서드임

    public static GlobalResponseDTO<Void> success(){
        return success(null);
    }

    public static GlobalResponseDTO<Void> error (CustomErrorCode customErrorCode){
        return new GlobalResponseDTO<>(customErrorCode.getCode(), customErrorCode.name(), null);
    }
}

// public final class GlobalResponseDTO<T> {
//     private final String code;
//     private final String message;
//     private final T payload;
//
//     // 모든 필드를 받는 생성자
//     public GlobalResponseDTO(String code, String message, T payload) { ... }
//
//     // getter (get 접두사 없이 필드명 그대로)
//     public String code() { return code; }
//     public String message() { return message; }
//     public T payload() { return payload; }
//
//     // equals(), hashCode(), toString() 도 자동 생성
// }