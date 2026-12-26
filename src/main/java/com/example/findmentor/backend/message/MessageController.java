
package com.example.findmentor.backend.message;

import com.example.findmentor.backend.message.dto.MessageResponse;
import com.example.findmentor.backend.message.dto.SendMessageRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Messages", description = "Endpoints for private messaging and conversation management")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @Operation(summary = "Send a message", description = "Sends a private message to another user.")
    @PostMapping("/api/users/{userId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse sendMessage(
            @PathVariable Long userId,
            @Valid @RequestBody SendMessageRequest request,
            Authentication authentication
    ) {
        return messageService.sendMessage(userId, request, authentication);
    }

    @Operation(summary = "Get conversation", description = "Returns the conversation between the authenticated user and another user.")
    @GetMapping("/api/messages/conversation/{userId}")
    public List<MessageResponse> getConversation(
            @PathVariable Long userId,
            Authentication authentication
    ) {
        return messageService.getConversation(userId, authentication);
    }

    @Operation(summary = "Get unread messages", description = "Returns all unread messages received by the authenticated user.")
    @GetMapping("/api/messages/unread")
    public List<MessageResponse> getUnreadMessages(Authentication authentication) {
        return messageService.getUnreadMessages(authentication);
    }

    @Operation(summary = "Get unread message count", description = "Returns the number of unread messages.")
    @GetMapping("/api/messages/unread/count")
    public long getUnreadMessageCount(Authentication authentication) {
        return messageService.getUnreadMessageCount(authentication);
    }

    @Operation(summary = "Mark conversation as read", description = "Marks messages received from a specific user as read.")
    @PutMapping("/api/messages/read/{senderId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markConversationAsRead(
            @PathVariable Long senderId,
            Authentication authentication
    ) {
        messageService.markConversationAsRead(senderId, authentication);
    }
}
