package com.meerkatgram.v1.domain.post.response;

import com.meerkatgram.v1.domain.post.entity.Post;

public record PostListItemResponseDTO(
    Long id,
    String image
) {
    public static PostListItemResponseDTO from(Post post){
        return new PostListItemResponseDTO(post.getId(), post.getImage());
    }
//     포스트를 담은 객체를 받고 객체 안에 담긴 id, image
    //팩토리 메서드 내가 받은 데이터로 나를 인스턴스화해서 내보내는것
}
