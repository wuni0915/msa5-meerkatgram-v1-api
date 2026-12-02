package com.meerkatgram.v1.domain.post.controller;

import com.meerkatgram.v1.domain.post.request.PostIndexRequestDTO;
import com.meerkatgram.v1.domain.post.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
// 클라이언트의 요청을 받는 창구
@RequiredArgsConstructor
// 필수 아규먼트들이 포함 되어있다면 생성자를 만들어주겠다?
@RequestMapping("/api/posts")
// 요청 종류/ api/ 위치/ :id <- 상세조회/ 세그먼트 파라미터임
public class PostController {
    private final PostService postService;
    @GetMapping()
//     프리픽스로 이미 해놨기때문에 소괄호 비워두면 됨
    public String index(
        @Valid PostIndexRequestDTO postIndexRequestDTO
    ){
        return postService.getPagination(postIndexRequestDTO);
    //     필요한 최소한의 기능만 만들어보고 실행 되는지 확인해보기
        //널이 올 수 있게끔 integer로 한것
    }
}
