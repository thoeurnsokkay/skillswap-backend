package com.skillswap.service;

import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.model.dto.request.MessageRequest;
import com.skillswap.model.dto.response.MessageResponse;
import com.skillswap.model.entity.*;
import com.skillswap.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final MatchRepository matchRepository;
    private final UserRepository userRepository;

    public List<MessageResponse> getMessages(Long matchId, Long currentUserId) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found"));

        if (!match.getUser1().getId().equals(currentUserId) &&
            !match.getUser2().getId().equals(currentUserId)) {
            throw new AccessDeniedException("Not a participant of this match");
        }

        return messageRepository.findByMatchIdOrderBySentAtAsc(matchId)
                .stream().map(MessageResponse::from).collect(Collectors.toList());
    }

    public MessageResponse sendMessage(MessageRequest.Send request, Long currentUserId) {
        Match match = matchRepository.findById(request.getMatchId())
                .orElseThrow(() -> new ResourceNotFoundException("Match not found"));

        if (!match.getUser1().getId().equals(currentUserId) &&
            !match.getUser2().getId().equals(currentUserId)) {
            throw new AccessDeniedException("Not a participant of this match");
        }

        if (!match.getStatus().equals("ACCEPTED")) {
            throw new IllegalStateException("Cannot send messages until match is accepted");
        }

        User sender = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Message message = Message.builder()
                .match(match).sender(sender)
                .content(request.getContent())
                .isRead(false)
                .sentAt(LocalDateTime.now())
                .build();

        return MessageResponse.from(messageRepository.save(message));
    }

    public void markAsRead(Long matchId, Long currentUserId) {
        List<Message> messages = messageRepository.findByMatchIdOrderBySentAtAsc(matchId);
        messages.stream()
                .filter(m -> !m.getSender().getId().equals(currentUserId) && !m.getIsRead())
                .forEach(m -> {
                    m.setIsRead(true);
                    messageRepository.save(m);
                });
    }

    public void deleteMessage(Long messageId, Long currentUserId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found"));
        if (!message.getSender().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You can only delete your own messages");
        }
        messageRepository.deleteById(messageId);
    }

    public MessageResponse editMessage(Long messageId, MessageRequest.Update request, Long currentUserId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found"));

        Match match = message.getMatch();
        if (!match.getUser1().getId().equals(currentUserId) && !match.getUser2().getId().equals(currentUserId)) {
            throw new AccessDeniedException("Not a participant of this match");
        }

        if (!message.getSender().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You can only edit your own messages");
        }

        message.setContent(request.getContent().trim());
        return MessageResponse.from(messageRepository.save(message));
    }
}
