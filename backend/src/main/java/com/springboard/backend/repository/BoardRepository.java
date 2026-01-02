package com.springboard.backend.repository;

import com.springboard.backend.entity.Board;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoardRepository extends JpaRepository<Board, Long> {

    // 제목 또는 내용으로 검색 (페이징)
    Page<Board> findByTitleContainingOrContentContaining(String title, String content, Pageable pageable);

    // 작성자로 게시글 찾기 (페이징)
    Page<Board> findByAuthorId(Long authorId, Pageable pageable);

    // 최신순으로 전체 조회 (페이징)
    Page<Board> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
