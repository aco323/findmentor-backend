package com.example.findmentor.backend.block;


import com.example.findmentor.backend.block.dto.BlockedUserResponse;
import com.example.findmentor.backend.common.exception.BlockAlreadyExistsException;
import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.common.exception.SelfBlockNotAllowedException;
import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BlockService {

    private final UserBlockRepository userBlockRepository;
    private final UserRepository userRepository;

    public BlockService(UserBlockRepository userBlockRepository,
                        UserRepository userRepository) {
        this.userBlockRepository = userBlockRepository;
        this.userRepository = userRepository;
    }
    @Transactional
    public void blockUser(Long blockedUserId, Authentication authentication) {

        User blocker = userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Current user not found"
                ));

        User blocked = userRepository.findById(blockedUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found"
                ));

        if (blocker.getId().equals(blocked.getId())) {
            throw new SelfBlockNotAllowedException(
                    "You cannot block yourself"
            );
        }

        if (userBlockRepository.existsByBlocker_IdAndBlocked_Id(
                blocker.getId(), blocked.getId())) {
            throw new BlockAlreadyExistsException(
                    "You have already blocked this user"
            );
        }

        UserBlock userBlock = new UserBlock();

        userBlock.setId(new UserBlockId(blocker.getId(), blocked.getId()));
        userBlock.setBlocker(blocker);
        userBlock.setBlocked(blocked);
        userBlock.setCreatedAt(LocalDateTime.now());

        userBlockRepository.save(userBlock);
    }
    @Transactional(readOnly = true)
    public List<BlockedUserResponse> getBlockedUsers(Authentication authentication) {

        User blocker = userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Current user not found"
                ));

        return userBlockRepository
                .findByBlocker_IdOrderByCreatedAtDesc(blocker.getId())
                .stream()
                .map(userBlock -> new BlockedUserResponse(
                        userBlock.getBlocked().getId(),
                        userBlock.getBlocked().getFirstName(),
                        userBlock.getBlocked().getLastName(),
                        userBlock.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }
    @Transactional
    public void unblockUser(Long blockedUserId, Authentication authentication) {

        User blocker = userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Current user not found"
                ));

        User blocked = userRepository.findById(blockedUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found"
                ));

        boolean blockExists = userBlockRepository.existsByBlocker_IdAndBlocked_Id(
                blocker.getId(), blocked.getId()
        );

        if (!blockExists) {
            throw new ResourceNotFoundException(
                    "Block not found"
            );
        }

        userBlockRepository.deleteByBlocker_IdAndBlocked_Id(
                blocker.getId(), blocked.getId()
        );
    }
}