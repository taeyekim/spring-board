package com.springboard.backend.controller;

import com.springboard.backend.dto.request.BoardRequest;
import com.springboard.backend.dto.response.BoardResponse;
import com.springboard.backend.service.BoardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;

    // 게시글 목록 조회 (페이징, 검색)
    @GetMapping
    public ResponseEntity<Page<BoardResponse>> getBoards(
            @RequestParam(defaultValue =  "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {

        Pageable pageable = PageRequest.of(page, size);
        Page<BoardResponse> responses = boardService.getBoards(pageable, keyword);
        return ResponseEntity.ok(responses);
    }

    // 게시글 상세 조회
    @GetMapping("/{boardId}")
    public ResponseEntity<BoardResponse> getBoard(@PathVariable Long boardId) {
        BoardResponse response = boardService.getBoard(boardId);
        return ResponseEntity.ok(response);
    }

    // 게시글 작성
    @PostMapping
    public ResponseEntity<BoardResponse> createBoard(
            @Valid @RequestBody BoardRequest request,
            Authentication authentication) {
        Long authorId = Long.parseLong(authentication.getName());
        BoardResponse response = boardService.createBoard(request, authorId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 게시글 수정
    @PutMapping("/{boardId}")
    public ResponseEntity<BoardResponse> updateBoard(
            @PathVariable Long boardId,
            @Valid @RequestBody BoardRequest request,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        BoardResponse response = boardService.updateBoard(boardId, request, userId);
        return ResponseEntity.ok(response);
    }

    // 게시글 삭제
    @DeleteMapping("/{boardId}")
    public ResponseEntity<Void> deleteBoard(
            @PathVariable Long boardId,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        boardService.deleteBoard(boardId, userId);
        return ResponseEntity.noContent().build();
    }


}
