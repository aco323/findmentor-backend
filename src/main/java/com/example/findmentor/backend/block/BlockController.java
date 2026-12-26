
package com.example.findmentor.backend.block;

import com.example.findmentor.backend.block.dto.BlockedUserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "User Blocking", description = "Endpoints for blocking and unblocking users")
public class BlockController {

    private final BlockService blockService;

    public BlockController(BlockService blockService) {
        this.blockService = blockService;
    }

    @Operation(summary = "Block a user", description = "Blocks a specific user and restricts interactions with them.")
    @PostMapping("/users/{userId}/block")
    @ResponseStatus(HttpStatus.CREATED)
    public void blockUser(
            @PathVariable Long userId,
            Authentication authentication
    ) {
        blockService.blockUser(userId, authentication);
    }

    @Operation(summary = "Get blocked users", description = "Returns the list of users blocked by the authenticated user.")
    @GetMapping("/blocks")
    public List<BlockedUserResponse> getBlockedUsers(Authentication authentication) {
        return blockService.getBlockedUsers(authentication);
    }

    @Operation(summary = "Unblock a user", description = "Removes a user from the authenticated user's block list.")
    @DeleteMapping("/users/{userId}/block")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unblockUser(
            @PathVariable Long userId,
            Authentication authentication
    ) {
        blockService.unblockUser(userId, authentication);
    }
}
