package com.springboard.backend.service;

import com.springboard.backend.dto.request.BoardRequest;
import com.springboard.backend.dto.response.BoardResponse;
import com.springboard.backend.entity.Board;
import com.springboard.backend.entity.User;
import com.springboard.backend.repository.BoardRepository;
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
class BoardServiceTest {

    @Mock
    private BoardRepository boardRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BoardService boardService;

    private User user;
    private Board board;
    private BoardRequest boardRequest;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("test@example.com")
                .nickname("테스트유저")
                .build();

        board = Board.builder()
                .id(1L)
                .title("테스트 제목")
                .content("테스트 내용")
                .author(user)
                .viewCount(0)
                .build();

        boardRequest = new BoardRequest();
        boardRequest.setTitle("테스트 제목");
        boardRequest.setContent("테스트 내용");
    }

    @Test
    @DisplayName("게시글 작성 성공")
    void createBoard_Success() {
        // given
        given(userRepository.findById(anyLong())).willReturn(Optional.of(user));
        given(boardRepository.save(any(Board.class))).willReturn(board);

        // when
        BoardResponse response = boardService.createBoard(boardRequest, 1L);

        // then
        assertThat(response).isNotNull();
        assertThat(response.getTitle()).isEqualTo("테스트 제목");
        assertThat(response.getContent()).isEqualTo("테스트 내용");
        assertThat(response.getAuthorNickname()).isEqualTo("테스트유저");
    }

    @Test
    @DisplayName("게시글 작성 실패 - 사용자 없음")
    void createBoard_Fail_UserNotFound() {
        // given
        given(userRepository.findById(anyLong())).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> boardService.createBoard(boardRequest, 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("사용자를 찾을 수 없습니다.");
    }

    @Test
    @DisplayName("게시글 상세 조회 성공")
    void getBoard_Success() {
        // given
        given(boardRepository.findById(anyLong())).willReturn(Optional.of(board));
        given(boardRepository.save(any(Board.class))).willReturn(board);

        // when
        BoardResponse response = boardService.getBoard(1L);

        // then
        assertThat(response).isNotNull();
        assertThat(response.getTitle()).isEqualTo("테스트 제목");
    }

    @Test
    @DisplayName("게시글 상세 조회 실패 - 게시글 없음")
    void getBoard_Fail_NotFound() {
        // given
        given(boardRepository.findById(anyLong())).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> boardService.getBoard(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("게시글을 찾을 수 없습니다.");
    }

    @Test
    @DisplayName("게시글 수정 성공")
    void updateBoard_Success() {
        // given
        BoardRequest updateRequest = new BoardRequest();
        updateRequest.setTitle("수정된 제목");
        updateRequest.setContent("수정된 내용");

        Board updatedBoard = Board.builder()
                .id(1L)
                .title("수정된 제목")
                .content("수정된 내용")
                .author(user)
                .build();

        given(boardRepository.findById(anyLong())).willReturn(Optional.of(board));
        given(boardRepository.save(any(Board.class))).willReturn(updatedBoard);

        // when
        BoardResponse response = boardService.updateBoard(1L, updateRequest, 1L);

        // then
        assertThat(response.getTitle()).isEqualTo("수정된 제목");
        assertThat(response.getContent()).isEqualTo("수정된 내용");
    }

    @Test
    @DisplayName("게시글 수정 실패 - 권한 없음")
    void updateBoard_Fail_NoPermission() {
        // given
        given(boardRepository.findById(anyLong())).willReturn(Optional.of(board));

        // when & then (다른 사용자 ID로 수정 시도)
        assertThatThrownBy(() -> boardService.updateBoard(1L, boardRequest, 999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("게시글을 수정할 권한이 없습니다.");
    }

    @Test
    @DisplayName("게시글 삭제 성공")
    void deleteBoard_Success() {
        // given
        given(boardRepository.findById(anyLong())).willReturn(Optional.of(board));

        // when
        boardService.deleteBoard(1L, 1L);

        // then
        verify(boardRepository).delete(board);
    }

    @Test
    @DisplayName("게시글 삭제 실패 - 권한 없음")
    void deleteBoard_Fail_NoPermission() {
        // given
        given(boardRepository.findById(anyLong())).willReturn(Optional.of(board));

        // when & then
        assertThatThrownBy(() -> boardService.deleteBoard(1L, 999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("게시글을 삭제할 권한이 없습니다.");
    }
}