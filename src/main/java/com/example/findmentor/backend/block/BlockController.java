package com.example.findmentor.backend.block;

import com.example.findmentor.backend.block.dto.BlockedUserResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BlockController {

    private final BlockService blockService;

    public BlockController(BlockService blockService) {
        this.blockService = blockService;
    }

    @PostMapping("/users/{userId}/block")
    @ResponseStatus(HttpStatus.CREATED)
    public void blockUser(
            @PathVariable Long userId,
            Authentication authentication) {

        blockService.blockUser(userId, authentication);
    }

    @GetMapping("/blocks")
    public List<BlockedUserResponse> getBlockedUsers(
            Authentication authentication) {

        return blockService.getBlockedUsers(authentication);
    }

    @DeleteMapping("/users/{userId}/block")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unblockUser(
            @PathVariable Long userId,
            Authentication authentication) {

        blockService.unblockUser(userId, authentication);
    }
}