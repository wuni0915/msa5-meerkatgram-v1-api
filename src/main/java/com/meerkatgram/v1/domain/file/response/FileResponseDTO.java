package com.meerkatgram.v1.domain.file.response;

public record FileResponseDTO(
    String fileUrl
) {
    public static FileResponseDTO from(String fileUrl){
        return new FileResponseDTO(fileUrl);
    }
}
