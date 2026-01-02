package com.springboard.backend.service;

import com.springboard.backend.dto.request.CommentRequest;
import com.springboard.backend.dto.response.CommentResponse;
import com.springboard.backend.entity.Board;
import com.springboard.backend.entity.Comment;
import com.springboard.backend.entity.User;
import com.springboard.backend.repository.BoardRepository;
import com.springboard.backend.repository.CommentRepository;
import com.springboard.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private BoardRepository boardRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CommentService commentService;

    private User user;
    private Board board;
    private Comment comment;
    private CommentRequest commentRequest;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("test@example.com")
                .nickname("테스트유저")
                .build();

        board = Board.builder()
                .id(1L)
                .title("테스트 게시글")
                .content("테스트 내용")
                .author(user)
                .build();

        comment = Comment.builder()
                .id(1L)
                .content("테스트 댓글")
                .board(board)
                .author(user)
                .build();

        commentRequest = new CommentRequest();
        commentRequest.setContent("테스트 댓글");
    }

    @Test
    @DisplayName("댓글 작성 성공")
    void createComment_Success() {
        // given
        given(boardRepository.findById(anyLong())).willReturn(Optional.of(board));
        given(userRepository.findById(anyLong())).willReturn(Optional.of(user));
        given(commentRepository.save(any(Comment.class))).willReturn(comment);

        // when
        CommentResponse response = commentService.createComment(1L, commentRequest, 1L);

        // then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).isEqualTo("테스트 댓글");
        assertThat(response.getAuthorId()).isEqualTo("테스트유저");
    }

    @Test
    @DisplayName("댓글 작성 실패 - 게시글 없음")
    void createComment_Fail_BoardNotFound() {
        // given
        given(boardRepository.findById(anyLong())).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> commentService.createComment(1L, commentRequest, 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("게시글을 찾을 수 없습니다.");
    }

    @Test
    @DisplayName("댓글 작성 실패 - 사용자 없음")
    void createComment_Fail_UserNotFound() {
        // given
        given(boardRepository.findById(anyLong())).willReturn(Optional.of(board));
        given(userRepository.findById(anyLong())).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> commentService.createComment(1L, commentRequest, 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("사용자를 찾을 수 없습니다.");
    }

    @Test
    @DisplayName("댓글 수정 성공")
    void updateComment_Success() {
        // given
        CommentRequest updateRequest = new CommentRequest();
        updateRequest.setContent("수정된 댓글");

        Comment updatedComment = Comment.builder()
                .id(1L)
                .content("수정된 댓글")
                .board(board)
                .author(user)
                .build();

        given(commentRepository.findById(anyLong())).willReturn(Optional.of(comment));
        given(commentRepository.save(any(Comment.class))).willReturn(updatedComment);

        // when
        CommentResponse response = commentService.updateComment(1L, updateRequest, 1L);

        // then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).isEqualTo("수정된 댓글");
    }

    @Test
    @DisplayName("댓글 수정 실패 - 댓글 없음")
    void updateComment_Fail_CommentNotFound() {
        // given
        given(commentRepository.findById(anyLong())).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> commentService.updateComment(1L, commentRequest, 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("댓글을 찾을 수 없습니다.");
    }

    @Test
    @DisplayName("댓글 수정 실패 - 권한 없음")
    void updateComment_Fail_NoPermission() {
        // given
        given(commentRepository.findById(anyLong())).willReturn(Optional.of(comment));

        // when & then (다른 사용자 ID로 수정 시도)
        assertThatThrownBy(() -> commentService.updateComment(1L, commentRequest, 999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("댓글을 수정할 권한이 없습니다.");
    }

    @Test
    @DisplayName("댓글 삭제 성공")
    void deleteComment_Success() {
        // given
        given(commentRepository.findById(anyLong())).willReturn(Optional.of(comment));

        // when
        commentService.deleteComment(1L, 1L);

        // then
        verify(commentRepository).delete(comment);
    }

    @Test
    @DisplayName("댓글 삭제 실패 - 댓글 없음")
    void deleteComment_Fail_CommentNotFound() {
        // given
        given(commentRepository.findById(anyLong())).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> commentService.deleteComment(1L, 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("댓글을 찾을 수 없습니다.");
    }

    @Test
    @DisplayName("댓글 삭제 실패 - 권한 없음")
    void deleteComment_Fail_NoPermission() {
        // given
        given(commentRepository.findById(anyLong())).willReturn(Optional.of(comment));

        // when & then
        assertThatThrownBy(() -> commentService.deleteComment(1L, 999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("댓글을 삭제할 권한이 없습니다.");
    }
}