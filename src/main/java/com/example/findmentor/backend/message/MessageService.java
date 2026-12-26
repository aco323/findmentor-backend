
package com.example.findmentor.backend.message;

import com.example.findmentor.backend.block.UserBlockRepository;
import com.example.findmentor.backend.common.exception.MessagingBlockedException;
import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.message.dto.MessageResponse;
import com.example.findmentor.backend.message.dto.SendMessageRequest;
import com.example.findmentor.backend.notification.NotificationService;
import com.example.findmentor.backend.notification.NotificationType;
import com.example.findmentor.backend.user.User;

import com.example.findmentor.backend.user.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final UserBlockRepository userBlockRepository;
    private final NotificationService notificationService;

    public MessageService(
            MessageRepository messageRepository,
            UserRepository userRepository,
            UserBlockRepository userBlockRepository,
            NotificationService notificationService
    ) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.userBlockRepository = userBlockRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public MessageResponse sendMessage(
            Long receiverId,
            SendMessageRequest request,
            Authentication authentication
    ) {
        User sender = getAuthenticatedUser(authentication);

        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User with id " + receiverId + " not found"
                ));

        if (sender.getId().equals(receiver.getId())) {
            throw new IllegalArgumentException(
                    "You cannot send a message to yourself"
            );
        }
        boolean isBlocked =
                userBlockRepository.existsByBlocker_IdAndBlocked_Id(
                        sender.getId(), receiver.getId()
                )
                        || userBlockRepository.existsByBlocker_IdAndBlocked_Id(
                        receiver.getId(), sender.getId()
                );

        if (isBlocked) {
            throw new MessagingBlockedException(
                    "You cannot send a message to this user"
            );
        }

        Message message = new Message();
        message.setContent(request.getContent());
        message.setCreatedAt(LocalDateTime.now());
        message.setSender(sender);
        message.setReceiver(receiver);

        Message savedMessage = messageRepository.save(message);

        notificationService.createNotification(
                receiver,
                sender,
                NotificationType.MESSAGE,
                sender.getFirstName() + " " + sender.getLastName()
                        + " sent you a message"
        );

        return mapToResponse(savedMessage);
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> getConversation(
            Long otherUserId,
            Authentication authentication
    ) {
        User currentUser = getAuthenticatedUser(authentication);

        if (!userRepository.existsById(otherUserId)) {
            throw new ResourceNotFoundException(
                    "User with id " + otherUserId + " not found"
            );
        }

        return messageRepository
                .findBySender_IdAndReceiver_IdOrSender_IdAndReceiver_IdOrderByCreatedAtAsc(
                        currentUser.getId(),
                        otherUserId,
                        otherUserId,
                        currentUser.getId()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> getUnreadMessages(
            Authentication authentication
    ) {
        User currentUser = getAuthenticatedUser(authentication);

        return messageRepository
                .findByReceiver_IdAndReadAtIsNull(currentUser.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public long getUnreadMessageCount(Authentication authentication) {
        User currentUser = getAuthenticatedUser(authentication);

        return messageRepository.countByReceiver_IdAndReadAtIsNull(
                currentUser.getId()
        );
    }

    @Transactional
    public void markConversationAsRead(
            Long senderId,
            Authentication authentication
    ) {
        User currentUser = getAuthenticatedUser(authentication);

        if (!userRepository.existsById(senderId)) {
            throw new ResourceNotFoundException(
                    "User with id " + senderId + " not found"
            );
        }

        List<Message> messages =
                messageRepository
                        .findBySender_IdAndReceiver_IdAndReadAtIsNull(
                                senderId,
                                currentUser.getId()
                        );

        LocalDateTime now = LocalDateTime.now();

        for (Message message : messages) {
            message.setReadAt(now);
        }

        messageRepository.saveAll(messages);
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Authenticated user not found"
                ));
    }

    private MessageResponse mapToResponse(Message message) {
        User sender = message.getSender();
        User receiver = message.getReceiver();

        return new MessageResponse(
                message.getId(),
                message.getContent(),
                message.getCreatedAt(),
                message.getReadAt(),
                sender.getId(),
                sender.getFirstName(),
                sender.getLastName(),
                receiver.getId(),
                receiver.getFirstName(),
                receiver.getLastName()
        );
    }
}
