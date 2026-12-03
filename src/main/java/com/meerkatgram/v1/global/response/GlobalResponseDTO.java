package com.meerkatgram.v1.global.response;

// 공통 레스폰스 규격 만들기
public record GlobalResponseDTO<T>(
    String code,
    String message,
    T payload
//  외부에서 데이터타입 받기
    //페이로드에 담기는건 어떤 요청이 왔느냐에 따라 매번 달라짐
) {
    private static final String SUCCESS_CODE = "00";
    private static final String SUCCESS_MESSAGE = "SUCCESS";
    //정적 팩토리 메소드
    public static <T> GlobalResponseDTO<T> success(T payload){
        return new GlobalResponseDTO<>(SUCCESS_CODE, SUCCESS_MESSAGE, payload);
    };
    //정적 메소드는 인스턴스화 하지 않더라도 바로 쓸 수 있는 메서드임
}
