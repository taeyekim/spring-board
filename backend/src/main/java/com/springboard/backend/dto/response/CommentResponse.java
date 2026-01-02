package com.springboard.backend.dto.response;

import com.springboard.backend.entity.Comment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentResponse {

    private Long id;
    private String content;
    private String authorNickname;  // 작성자 닉네임
    private Long authorId;  // 작성자 ID
    private Long boardId;  // 게시글 ID
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Entity를 DTO로 변환하는 메서드
    public static CommentResponse from(Comment comment, String authorNickname, Long authorId, Long boardId) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .authorNickname(authorNickname)
                .authorId(authorId)
                .boardId(boardId)
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .build();
    }
}
