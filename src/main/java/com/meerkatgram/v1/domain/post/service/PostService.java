package com.meerkatgram.v1.domain.post.service;

import com.meerkatgram.v1.domain.post.entity.Post;
import com.meerkatgram.v1.domain.post.entity.PostWithAuthor;
import com.meerkatgram.v1.domain.post.mapper.LikeMapper;
import com.meerkatgram.v1.domain.post.mapper.PostMapper;
import com.meerkatgram.v1.domain.post.request.PostIndexRequestDTO;
import com.meerkatgram.v1.domain.post.response.PostDetailResponseDTO;
import com.meerkatgram.v1.domain.post.response.PostPaginationResponseDTO;
import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor // 생성자 자동 생성해줌 이거랑 @Mapper로 빈 자동 등록이라
// 진짜 겁나 단축 되는듯
public class PostService {
    private final PostMapper postMapper;
    private final LikeMapper likeMapper;
    //이 매퍼 자체도 빈 등록이 되어있음. 매퍼라는 어노테이션에 스프링의 빈으로 등록하겠다는 코드들이 다 드가있음

    // public PostService(PostMapper postMapper){
    //     this.postMapper = postMapper;
    // //     여기서 DI가 사용됨 인스턴스화 안해도 di땜에 ㄱㅊㄱㅊ
    // }
    public PostPaginationResponseDTO getPagination(PostIndexRequestDTO postIndexRequestDTO){
        int page = postIndexRequestDTO.page();
        int limit = postIndexRequestDTO.limit();

        int offset = page * limit;

        List<Post> pagination = postMapper.pagination(offset, limit +1);
        boolean hasNext = pagination.size() > limit;

        // int nextOffset = (page + 1) * limit;
        // List<Post> nextPagination = postMapper.pagination(nextOffset, limit + 1)
        // >만약 없는 인덱스를 전달해주면, 예외가 발생한다.
        // >그래서 마지막 페이지일 경우레는 subList()를 하지 않고, DB 조회 결과를 그대로 사용
        return PostPaginationResponseDTO.from(
            hasNext ? pagination.subList(0, limit) : pagination,
            page,
            hasNext
        );
        //메서드를 인스턴스화 하지 않더라도 바로 사용 가능은 스태틱 특징
        //모든게 다 있는 데이터를 전달,
        //팩토리 패턴을 만들어두지 않으면
    }

    public PostDetailResponseDTO getDetail(Long id){
        //Optional<T>: 값이 있을수도 있고 없을수도 있는(NULL) 상태를 명시적으로 표현하기 위한 클래스.
        //Optional<T>. orElseThrow(): 결과가 null일 경우 실행할 처리를 작성하는 메소드
        //결과가 null이 아닐경우는 <T>의 결과를 반환.
        //게시글 조회
        PostWithAuthor post = postMapper.findWithAuthorById(id)
        //널이 올수도 있다는걸 강제적으로 알려줌 이거에 관한 처리를 안하면 에러가 뜸
        //DB에서 검색한 결과가 없을때 널로 올 수 있다.
            .orElseThrow(()-> new BusinessException(CustomErrorCode.NOT_FOUND_RESOURCE_ERROR, "이미 삭제된 게시글"));
        //게시글의 좋아요 갯수 조회
        long likeCount = likeMapper.countByPostId(id);

        // TODO:로그인한 유저가 해당 게시글의 좋아요 여부 획득 처리 구현 필요
        boolean liked = false;
        // TODO: 코멘트 기능 추후에 시간 여유 있으면 추가 할 것.
        return PostDetailResponseDTO.from(post, likeCount, liked);
    }

}
