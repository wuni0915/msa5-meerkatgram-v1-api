package com.meerkatgram.v1.domain.post.controller;

import com.meerkatgram.v1.domain.post.request.PostIndexRequestDTO;
import com.meerkatgram.v1.domain.post.response.PostDetailResponseDTO;
import com.meerkatgram.v1.domain.post.response.PostPaginationResponseDTO;
import com.meerkatgram.v1.domain.post.service.PostService;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts")
public class PostController {
    private final PostService postService;

    // @PreAuthorize("isAuthenticated()")
    @GetMapping()
    public ResponseEntity<GlobalResponseDTO<PostPaginationResponseDTO>> index(
        @Valid PostIndexRequestDTO postIndexRequestDTO
    ){
        PostPaginationResponseDTO result = postService.getPagination(postIndexRequestDTO);
        return ResponseEntity
            .status(HttpStatus.OK)
            // Httpstatus 이것도 이넘객체임
            .body(GlobalResponseDTO.success(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GlobalResponseDTO<PostDetailResponseDTO>> show(
        @Min(value = 1) @PathVariable Long id
        //이때 세그먼트 파라미터 명과 반드시 똑같아야됨 아님 인식 안됨
    ) {
        PostDetailResponseDTO result = postService.getDetail(id);
        return ResponseEntity
            .ok(GlobalResponseDTO.success(result));
    }
}
