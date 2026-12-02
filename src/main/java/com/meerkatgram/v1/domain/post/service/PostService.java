package com.meerkatgram.v1.domain.post.service;

import com.meerkatgram.v1.domain.post.request.PostIndexRequestDTO;
import org.springframework.stereotype.Service;

@Service
// 자바가 관리해주는 객체를 빈이라고 한다...자동으로 인스턴스화 해둠
//이 클래스는 비즈니스 로직(실제 일 처리)을 담당하는 서비스
public class PostService {
    public String getPagination(PostIndexRequestDTO postIndexRequestDTO){
        int page = postIndexRequestDTO.page();
        int limit = postIndexRequestDTO.limit();
        //페이지가 0일 경우 1페이지 반환
        // int offset = postIndexRequestDTO.page() * postIndexRequestDTO.limit();
        int offset = page * limit;
        return String.format("서비스: %d", postIndexRequestDTO.page());
    }
}
