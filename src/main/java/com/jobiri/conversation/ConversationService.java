package com.jobiri.conversation;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private static final String FROM_HR = "hr";

    private final ConversationRepository conversationRepository;

    public List<Conversation> findAll() {
        return conversationRepository.findAll();
    }

    @Transactional
    public List<Conversation> send(SendMessageRequest request) {
        ChatMessage message = new ChatMessage(FROM_HR, request.text().trim(), Instant.now());
        Map<String, Conversation> existing = conversationRepository.findAllById(request.candidateIds()).stream()
                .collect(Collectors.toMap(Conversation::getCandidateId, Function.identity()));
        List<Conversation> chats = request.candidateIds().stream().distinct()
                .map(id -> add(existing.getOrDefault(id, new Conversation()), id, message)).toList();
        return conversationRepository.saveAll(chats);
    }

    @Transactional
    public void markRead(String candidateId) {
        conversationRepository.findById(candidateId).ifPresent(chat -> chat.setUnread(false));
    }

    private Conversation add(Conversation chat, String candidateId, ChatMessage message) {
        List<ChatMessage> messages = chat.getMessages() == null ? new ArrayList<>() : new ArrayList<>(chat.getMessages());
        messages.add(message);
        chat.setCandidateId(candidateId);
        chat.setMessages(messages);
        return chat;
    }
}
