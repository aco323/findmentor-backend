
package com.example.findmentor.backend.message;

import com.example.findmentor.backend.message.dto.MessageResponse;
import com.example.findmentor.backend.message.dto.SendMessageRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping("/api/users/{userId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse sendMessage(
            @PathVariable Long userId,
            @Valid @RequestBody SendMessageRequest request,
            Authentication authentication
    ) {
        return messageService.sendMessage(userId, request, authentication);
    }

    @GetMapping("/api/messages/conversation/{userId}")
    public List<MessageResponse> getConversation(
            @PathVariable Long userId,
            Authentication authentication
    ) {
        return messageService.getConversation(userId, authentication);
    }

    @GetMapping("/api/messages/unread")
    public List<MessageResponse> getUnreadMessages(
            Authentication authentication
    ) {
        return messageService.getUnreadMessages(authentication);
    }

    @GetMapping("/api/messages/unread/count")
    public long getUnreadMessageCount(Authentication authentication) {
        return messageService.getUnreadMessageCount(authentication);
    }

    @PutMapping("/api/messages/read/{senderId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markConversationAsRead(
            @PathVariable Long senderId,
            Authentication authentication
    ) {
        messageService.markConversationAsRead(senderId, authentication);
    }
}
