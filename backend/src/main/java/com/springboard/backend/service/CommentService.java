package com.springboard.backend.service;

import com.springboard.backend.dto.request.CommentRequest;
import com.springboard.backend.dto.response.CommentResponse;
import com.springboard.backend.entity.Board;
import com.springboard.backend.entity.Comment;
import com.springboard.backend.entity.User;
import com.springboard.backend.repository.BoardRepository;
import com.springboard.backend.repository.CommentRepository;
import com.springboard.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

    private final CommentRepository commentRepository;
    private final BoardRepository boardRepository;
    private final UserRepository userRepository;

    // 댓글 목록 조회
    public List<CommentResponse> getComments(Long boardId) {
        List<Comment> comments = commentRepository.findByBoardIdOrderByCreatedAtDesc(boardId);
        return comments.stream()
                .map(comment -> CommentResponse.from(
                        comment,
                        comment.getAuthor().getNickname(),
                        comment.getAuthor().getId(),
                        comment.getBoard().getId()
                ))
                .collect(Collectors.toList());
    }

    // 댓글 작성
    @Transactional
    public CommentResponse createComment(Long boardId, CommentRequest request, Long authorId) {
        // 게시글 조회
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));

        // 작성자 조회
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        // Comment Entity 생성
        Comment comment = Comment.builder()
                .content(request.getContent())
                .board(board)
                .author(author)
                .build();

        // DB에 저장
        Comment savedComment = commentRepository.save(comment);

        return CommentResponse.from(savedComment, author.getNickname(), author.getId(), board.getId());
    }

    // 댓글 수정
    @Transactional
    public CommentResponse updateComment(Long commentId, CommentRequest request, Long userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("댓글을 찾을 수 없습니다."));

        // 권한 체크 (작성자만 수정 가능)
        if (!comment.getAuthor().getId().equals(userId)) {
            throw new RuntimeException("댓글을 수정할 권한이 없습니다.");
        }

        // 댓글 수정
        comment.update(request.getContent());
        Comment updatedComment = commentRepository.save(comment);

        return CommentResponse.from(
                updatedComment, 
                comment.getAuthor().getNickname(), 
                comment.getAuthor().getId(), 
                comment.getBoard().getId()
        );
    }


    // 댓글 삭제
    @Transactional
    public void deleteComment(Long commentId, Long userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("댓글을 찾을 수 없습니다."));

        // 권한 체크
        if (!comment.getAuthor().getId().equals(userId)) {
            throw new RuntimeException("댓글을 삭제할 권한이 없습니다.");
        }

        // 삭제
        commentRepository.delete(comment);
    }
}
