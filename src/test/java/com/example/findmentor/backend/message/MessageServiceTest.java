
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserBlockRepository userBlockRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private MessageService messageService;

    @Test
    void sendMessage_shouldSendMessageSuccessfully() {
        User sender = createUser(1L, "Marko", "Markovic");
        User receiver = createUser(2L, "Petar", "Petrovic");

        SendMessageRequest request = new SendMessageRequest();
        request.setContent("Hello!");

        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(sender));
        when(userRepository.findById(2L))
                .thenReturn(Optional.of(receiver));
        when(userBlockRepository.existsByBlocker_IdAndBlocked_Id(1L, 2L))
                .thenReturn(false);
        when(userBlockRepository.existsByBlocker_IdAndBlocked_Id(2L, 1L))
                .thenReturn(false);
        when(messageRepository.save(any(Message.class)))
                .thenAnswer(invocation -> {
                    Message message = invocation.getArgument(0);
                    message.setId(10L);
                    return message;
                });

        MessageResponse result =
                messageService.sendMessage(2L, request, authentication);

        assertEquals(10L, result.getId());
        assertEquals("Hello!", result.getContent());
        assertEquals(1L, result.getSenderId());
        assertEquals(2L, result.getReceiverId());

        verify(messageRepository).save(any(Message.class));
        verify(notificationService).createNotification(
                eq(receiver),
                eq(sender),
                eq(NotificationType.MESSAGE),
                eq("Marko Markovic sent you a message")
        );
    }

    @Test
    void sendMessage_shouldThrowException_whenSenderDoesNotExist() {
        SendMessageRequest request = new SendMessageRequest();

        when(authentication.getName()).thenReturn("unknown@example.com");
        when(userRepository.findByEmailIgnoreCase("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> messageService.sendMessage(2L, request, authentication)
        );

        verify(messageRepository, never()).save(any(Message.class));
        verifyNoInteractions(notificationService);
    }

    @Test
    void sendMessage_shouldThrowException_whenReceiverDoesNotExist() {
        User sender = createUser(1L, "Marko", "Markovic");

        SendMessageRequest request = new SendMessageRequest();

        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(sender));
        when(userRepository.findById(2L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> messageService.sendMessage(2L, request, authentication)
        );

        verify(messageRepository, never()).save(any(Message.class));
    }

    @Test
    void sendMessage_shouldThrowException_whenSendingMessageToSelf() {
        User user = createUser(1L, "Marko", "Markovic");

        SendMessageRequest request = new SendMessageRequest();

        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(user));
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        assertThrows(
                IllegalArgumentException.class,
                () -> messageService.sendMessage(1L, request, authentication)
        );

        verify(messageRepository, never()).save(any(Message.class));
    }

    @Test
    void sendMessage_shouldThrowException_whenSenderBlockedReceiver() {
        User sender = createUser(1L, "Marko", "Markovic");
        User receiver = createUser(2L, "Petar", "Petrovic");

        SendMessageRequest request = new SendMessageRequest();

        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(sender));
        when(userRepository.findById(2L))
                .thenReturn(Optional.of(receiver));
        when(userBlockRepository.existsByBlocker_IdAndBlocked_Id(1L, 2L))
                .thenReturn(true);

        assertThrows(
                MessagingBlockedException.class,
                () -> messageService.sendMessage(2L, request, authentication)
        );

        verify(messageRepository, never()).save(any(Message.class));
        verifyNoInteractions(notificationService);
    }

    @Test
    void sendMessage_shouldThrowException_whenReceiverBlockedSender() {
        User sender = createUser(1L, "Marko", "Markovic");
        User receiver = createUser(2L, "Petar", "Petrovic");

        SendMessageRequest request = new SendMessageRequest();

        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(sender));
        when(userRepository.findById(2L))
                .thenReturn(Optional.of(receiver));
        when(userBlockRepository.existsByBlocker_IdAndBlocked_Id(1L, 2L))
                .thenReturn(false);
        when(userBlockRepository.existsByBlocker_IdAndBlocked_Id(2L, 1L))
                .thenReturn(true);

        assertThrows(
                MessagingBlockedException.class,
                () -> messageService.sendMessage(2L, request, authentication)
        );

        verify(messageRepository, never()).save(any(Message.class));
    }

    @Test
    void getConversation_shouldReturnMessages() {
        User currentUser = createUser(1L, "Marko", "Markovic");
        User otherUser = createUser(2L, "Petar", "Petrovic");

        Message message = createMessage(
                10L, "Hello!", currentUser, otherUser
        );

        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(currentUser));
        when(userRepository.existsById(2L)).thenReturn(true);
        when(messageRepository
                .findBySender_IdAndReceiver_IdOrSender_IdAndReceiver_IdOrderByCreatedAtAsc(
                        1L, 2L, 2L, 1L
                )).thenReturn(List.of(message));

        List<MessageResponse> result =
                messageService.getConversation(2L, authentication);

        assertEquals(1, result.size());
        assertEquals("Hello!", result.get(0).getContent());
        assertEquals(1L, result.get(0).getSenderId());

        verify(messageRepository)
                .findBySender_IdAndReceiver_IdOrSender_IdAndReceiver_IdOrderByCreatedAtAsc(
                        1L, 2L, 2L, 1L
                );
    }

    @Test
    void getConversation_shouldThrowException_whenOtherUserDoesNotExist() {
        User currentUser = createUser(1L, "Marko", "Markovic");

        when(authentication.getName()).thenReturn("marko@example.com");
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(currentUser));
        when(userRepository.existsById(2L)).thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> messageService.getConversation(2L, authentication)
        );

        verifyNoInteractions(messageRepository);
    }

    @Test
    void getUnreadMessages_shouldReturnUnreadMessages() {
        User receiver = createUser(2L, "Petar", "Petrovic");
        User sender = createUser(1L, "Marko", "Markovic");

        Message message = createMessage(
                10L, "Hello!", sender, receiver
        );

        when(authentication.getName()).thenReturn("petar@example.com");
        when(userRepository.findByEmailIgnoreCase("petar@example.com"))
                .thenReturn(Optional.of(receiver));
        when(messageRepository.findByReceiver_IdAndReadAtIsNull(2L))
                .thenReturn(List.of(message));

        List<MessageResponse> result =
                messageService.getUnreadMessages(authentication);

        assertEquals(1, result.size());
        assertEquals("Hello!", result.get(0).getContent());

        verify(messageRepository).findByReceiver_IdAndReadAtIsNull(2L);
    }

    @Test
    void getUnreadMessageCount_shouldReturnCount() {
        User receiver = createUser(2L, "Petar", "Petrovic");

        when(authentication.getName()).thenReturn("petar@example.com");
        when(userRepository.findByEmailIgnoreCase("petar@example.com"))
                .thenReturn(Optional.of(receiver));
        when(messageRepository.countByReceiver_IdAndReadAtIsNull(2L))
                .thenReturn(5L);

        long result =
                messageService.getUnreadMessageCount(authentication);

        assertEquals(5L, result);

        verify(messageRepository).countByReceiver_IdAndReadAtIsNull(2L);
    }

    @Test
    void markConversationAsRead_shouldMarkMessagesAsRead() {
        User receiver = createUser(2L, "Petar", "Petrovic");
        User sender = createUser(1L, "Marko", "Markovic");

        Message message1 = createMessage(
                10L, "Hello!", sender, receiver
        );
        Message message2 = createMessage(
                11L, "How are you?", sender, receiver
        );

        when(authentication.getName()).thenReturn("petar@example.com");
        when(userRepository.findByEmailIgnoreCase("petar@example.com"))
                .thenReturn(Optional.of(receiver));
        when(userRepository.existsById(1L)).thenReturn(true);
        when(messageRepository.findBySender_IdAndReceiver_IdAndReadAtIsNull(
                1L, 2L
        )).thenReturn(List.of(message1, message2));

        messageService.markConversationAsRead(1L, authentication);

        assertNotNull(message1.getReadAt());
        assertNotNull(message2.getReadAt());

        verify(messageRepository).saveAll(List.of(message1, message2));
    }

    @Test
    void markConversationAsRead_shouldThrowException_whenSenderDoesNotExist() {
        User receiver = createUser(2L, "Petar", "Petrovic");

        when(authentication.getName()).thenReturn("petar@example.com");
        when(userRepository.findByEmailIgnoreCase("petar@example.com"))
                .thenReturn(Optional.of(receiver));
        when(userRepository.existsById(1L)).thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> messageService.markConversationAsRead(1L, authentication)
        );

        verify(messageRepository, never()).saveAll(anyList());
    }

    private User createUser(Long id, String firstName, String lastName) {
        User user = new User();
        user.setId(id);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(firstName.toLowerCase() + "@example.com");
        return user;
    }

    private Message createMessage(
            Long id,
            String content,
            User sender,
            User receiver
    ) {
        Message message = new Message();
        message.setId(id);
        message.setContent(content);
        message.setCreatedAt(LocalDateTime.now());
        message.setSender(sender);
        message.setReceiver(receiver);
        return message;
    }
}
