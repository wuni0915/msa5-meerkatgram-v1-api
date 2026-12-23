package com.meerkatgram.v1.domain.post.entity;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class Post {
    private Long id;
    //왜 널이 드갈수 있냐
    //인서트할때 포스트를 이용할건데 포스트의 값을 채우고 데이터베이스에 전달할건데 이때
    //아이디가 채워지나? 어토인크리먼트라 비워져서 보냄 그래서 널 허용 해야된다.
    //엔티티쪽은 보통 기본형으로 두지는 않는다.
    private Long userId;
    private String content;
    private String image;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    //연산같은거 쓸 때도 있기때문에 스트링 보다는 보통 시분초가 있는 로컬데이트타임
}
//셀렉트 해옴/ 프라이빗이라 접근이 안됨
//접근 방법을 만들어야됨
//롬복에 있는 게터라는 어노테이션을 활용
