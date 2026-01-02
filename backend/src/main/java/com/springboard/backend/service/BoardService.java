package com.springboard.backend.service;

import com.springboard.backend.dto.request.BoardRequest;
import com.springboard.backend.dto.response.BoardResponse;
import com.springboard.backend.entity.Board;
import com.springboard.backend.entity.User;
import com.springboard.backend.repository.BoardRepository;
import com.springboard.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoardService {

    private final BoardRepository boardRepository;
    private final UserRepository userRepository;

    // 게시글 목록 조회 (페이징, 검색)
    public Page<BoardResponse> getBoards(Pageable pageable, String keyword) {
        Page<Board> boards;

        if (keyword != null && !keyword.isBlank()) {
            // 검색어가 있으면 검색
            boards = boardRepository.findByTitleContainingOrContentContaining(
                    keyword, keyword, pageable);
        } else {
            // 검색어가 없으면 전체 조회 (최신순)
            boards = boardRepository.findAllByOrderByCreatedAtDesc(pageable);
        }

        // Entity -> DTO 변환
        return boards.map(board -> BoardResponse.from(
                board, 
                board.getAuthor().getNickname(), 
                board.getAuthor().getId()
        ));
    }

    // 게시글 상세 조회
    @Transactional
    public BoardResponse getBoard(Long boardId) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));

        // 조회수 증가
        board.increaseViewCount();
        boardRepository.save(board); // 변경사항 저장

        return BoardResponse.from(board, board.getAuthor().getNickname(), board.getAuthor().getId());
    }

    // 게시글 작성
    @Transactional
    public BoardResponse createBoard(BoardRequest request, Long authorId) {
        // 작성자 조회
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        // Board Entity 생성
        Board board = Board.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .author(author)
                .viewCount(0)
                .build();

        // DB에 저장
        Board savedBoard = boardRepository.save(board);

        // author 정보를 명시적으로 전달 (LAZY 로딩 문제 방지)
        return BoardResponse.from(savedBoard, author.getNickname(), author.getId());
    }

    // 게시글 수정
    @Transactional
    public BoardResponse updateBoard(Long boardId, BoardRequest request, Long userId) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));

        // 권한 체크
        if (!board.getAuthor().getId().equals(userId)) {
            throw new RuntimeException("게시글을 수정할 권한이 없습니다.");
        }

        // 게시글 수정
        board.update(request.getTitle(), request.getContent());
        Board updatedBoard = boardRepository.save(board);

        return BoardResponse.from(updatedBoard, board.getAuthor().getNickname(), board.getAuthor().getId());
    }

    // 게시글 삭제
    @Transactional
    public void deleteBoard(Long boardId, Long userId) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));

        // 권한 체크
        if (!board.getAuthor().getId().equals(userId)) {
            throw new RuntimeException("게시글을 삭제할 권한이 없습니다.");
        }

        // 삭제
        boardRepository.delete(board);
    }


}
