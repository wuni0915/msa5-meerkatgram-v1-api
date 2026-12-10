package com.meerkatgram.v1.domain.post.mapper;

import com.meerkatgram.v1.domain.post.entity.Post;
import com.meerkatgram.v1.domain.post.entity.PostWithAuthor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface PostMapper {
    //삭제 되지 않은 게시글 목록 조회
    List<Post> pagination(@Param("offset") int offset, @Param("limit") int limit);
    //포스트객체를 여러개로 담은것  List
    //파라미터한테 뭔가를 적용시키겠다가 됨 파람이라는어노테이션을 썼는데 추후에 만들 xml파일쪽에 쿼리문을 작성하는데 #{offset} 이런식의 프리패어드 스태이트먼트 방식으로 연결 할거임
    //이때 프리패어드 스태이트먼트 값에 저 값을 넣겠다 가 됨.

    //삭제 되지 않은 게시글(작성자 정보 포함)조회
    Optional<PostWithAuthor> findWithAuthorById(@Param("id") Long id);
}
//매퍼 클래스는 내부에 필요한 추상메서드만
