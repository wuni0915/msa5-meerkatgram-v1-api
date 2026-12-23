package com.meerkatgram.v1.domain.post.response;

import com.meerkatgram.v1.domain.post.entity.Post;

import java.util.List;

public record PostPaginationResponseDTO(
    List<PostListItemResponseDTO> posts,
    // 포스트 엔티티가 가지고있는것들이 다 나온거임 이미지 아이디를 제외한 것들은 값을 안받도록 해야댐
    int page,
    boolean hasNext

) {
    //정적 팩토리 메소드
    public static PostPaginationResponseDTO from(List<Post> posts, int page, boolean hasNext){
        return new PostPaginationResponseDTO(
            posts.stream().map(PostListItemResponseDTO::from).toList(), page, hasNext
        );
    }
}
//프라이빗과 파이널 변수선언 후 모든 필드 생성자 자동 생성 후 게터 리턴
//람다식