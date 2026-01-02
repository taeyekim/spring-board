package com.springboard.backend.repository;

import com.springboard.backend.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    // 게시글 ID로 댓글 목록 조회(최신순)
    List<Comment> findByBoardIdOrderByCreatedAtDesc(Long boardId);

    // 게시글 ID로 댓글 개수 조회
    long countByBoardId(Long boardId);

    // 작성자 ID로 댓글 목록 조회
    List<Comment> findByAuthorId(Long authorId);
}
