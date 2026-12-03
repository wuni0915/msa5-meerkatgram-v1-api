package com.meerkatgram.v1.domain.post.service;

import com.meerkatgram.v1.domain.post.entity.Post;
import com.meerkatgram.v1.domain.post.mapper.PostMapper;
import com.meerkatgram.v1.domain.post.request.PostIndexRequestDTO;
import com.meerkatgram.v1.domain.post.response.PostPaginationResponseDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
// @RequiredArgsConstructor 생성자 자동 생성해줌 이거랑 @Mapper로 빈 자동 등록이라
// 진짜 겁나 단축 되는듯
public class PostService {
    private final PostMapper postMapper;
    //이 매퍼 자체도 빈 등록이 되어있음. 매퍼라는 어노테이션에 스프링의 빈으로 등록하겠다는 코드들이 다 드가있음

    public PostService(PostMapper postMapper){
        this.postMapper = postMapper;
    //     여기서 DI가 사용됨 인스턴스화 안해도 di땜에 ㄱㅊㄱㅊ
    }
    public PostPaginationResponseDTO getPagination(PostIndexRequestDTO postIndexRequestDTO){
        int page = postIndexRequestDTO.page();
        int limit = postIndexRequestDTO.limit();

        int offset = page * limit;

        List<Post> pagination = postMapper.pagination(offset, limit +1);
        // 다음 페이지 여부 확인을 위해 limit + 1 해서 조회
        //조회 결과 개수가 limit보다 클 경우, 다음 페이지 정보가 있다ㅏ.
        boolean hasNext = pagination.size() > limit;

        // int nextOffset = (page + 1) * limit;
        // List<Post> nextPagination = postMapper.pagination(nextOffset, limit + 1);
        PostPaginationResponseDTO postPaginationResponseDTO = new PostPaginationResponseDTO(pagination, page, hasNext);

        return postPaginationResponseDTO;
    }
}
