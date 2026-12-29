
package com.example.findmentor.backend.block;

import com.example.findmentor.backend.block.dto.BlockedUserResponse;
import com.example.findmentor.backend.common.exception.BlockAlreadyExistsException;
import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.common.exception.SelfBlockNotAllowedException;
import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BlockServiceTest {

    private UserBlockRepository userBlockRepository;
    private UserRepository userRepository;
    private BlockService blockService;

    private User blocker;
    private User blocked;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        userBlockRepository = mock(UserBlockRepository.class);
        userRepository = mock(UserRepository.class);

        blockService = new BlockService(
                userBlockRepository,
                userRepository
        );

        blocker = mock(User.class);
        blocked = mock(User.class);

        authentication = new UsernamePasswordAuthenticationToken(
                "marko@example.com",
                "password"
        );

        when(blocker.getId()).thenReturn(1L);
        when(blocker.getEmail()).thenReturn("marko@example.com");

        when(blocked.getId()).thenReturn(2L);
        when(blocked.getFirstName()).thenReturn("Petar");
        when(blocked.getLastName()).thenReturn("Petrovic");
    }

    @Test
    void blockUserShouldSaveBlock() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(blocker));

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(blocked));

        when(userBlockRepository.existsByBlocker_IdAndBlocked_Id(1L, 2L))
                .thenReturn(false);

        blockService.blockUser(2L, authentication);

        verify(userBlockRepository).save(any(UserBlock.class));
    }

    @Test
    void blockUserShouldThrowWhenCurrentUserNotFound() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> blockService.blockUser(2L, authentication)
        );

        verify(userBlockRepository, never()).save(any());
    }

    @Test
    void blockUserShouldThrowWhenBlockedUserNotFound() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(blocker));

        when(userRepository.findById(2L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> blockService.blockUser(2L, authentication)
        );

        verify(userBlockRepository, never()).save(any());
    }

    @Test
    void blockUserShouldThrowWhenUserBlocksThemselves() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(blocker));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(blocker));

        assertThrows(
                SelfBlockNotAllowedException.class,
                () -> blockService.blockUser(1L, authentication)
        );

        verify(userBlockRepository, never()).save(any());
    }

    @Test
    void blockUserShouldThrowWhenBlockAlreadyExists() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(blocker));

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(blocked));

        when(userBlockRepository.existsByBlocker_IdAndBlocked_Id(1L, 2L))
                .thenReturn(true);

        assertThrows(
                BlockAlreadyExistsException.class,
                () -> blockService.blockUser(2L, authentication)
        );

        verify(userBlockRepository, never()).save(any());
    }

    @Test
    void getBlockedUsersShouldReturnBlockedUsers() {
        UserBlock userBlock = mock(UserBlock.class);

        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(blocker));

        when(userBlockRepository.findByBlocker_IdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(userBlock));

        when(userBlock.getBlocked()).thenReturn(blocked);

        List<BlockedUserResponse> result =
                blockService.getBlockedUsers(authentication);

        assertEquals(1, result.size());
        assertEquals(2L, result.get(0).getUserId());
        assertEquals("Petar", result.get(0).getFirstName());
        assertEquals("Petrovic", result.get(0).getLastName());
    }

    @Test
    void getBlockedUsersShouldReturnEmptyList() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(blocker));

        when(userBlockRepository.findByBlocker_IdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of());

        List<BlockedUserResponse> result =
                blockService.getBlockedUsers(authentication);

        assertTrue(result.isEmpty());
    }

    @Test
    void getBlockedUsersShouldThrowWhenCurrentUserNotFound() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> blockService.getBlockedUsers(authentication)
        );
    }

    @Test
    void unblockUserShouldDeleteBlock() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(blocker));

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(blocked));

        when(userBlockRepository.existsByBlocker_IdAndBlocked_Id(1L, 2L))
                .thenReturn(true);

        blockService.unblockUser(2L, authentication);

        verify(userBlockRepository)
                .deleteByBlocker_IdAndBlocked_Id(1L, 2L);
    }

    @Test
    void unblockUserShouldThrowWhenCurrentUserNotFound() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> blockService.unblockUser(2L, authentication)
        );
    }

    @Test
    void unblockUserShouldThrowWhenBlockedUserNotFound() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(blocker));

        when(userRepository.findById(2L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> blockService.unblockUser(2L, authentication)
        );
    }

    @Test
    void unblockUserShouldThrowWhenBlockDoesNotExist() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(blocker));

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(blocked));

        when(userBlockRepository.existsByBlocker_IdAndBlocked_Id(1L, 2L))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> blockService.unblockUser(2L, authentication)
        );

        verify(userBlockRepository, never())
                .deleteByBlocker_IdAndBlocked_Id(anyLong(), anyLong());
    }
}
