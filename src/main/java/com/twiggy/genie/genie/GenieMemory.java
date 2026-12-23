package com.twiggy.genie.genie;

import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class GenieMemory {
    private final Map<String, Deque<Message>> histories = new ConcurrentHashMap<>();
    private static final int MAX_MESSAGES = 20;

    public List<Message> messages(String userId, String conversationId) {
        Deque<Message> history = histories.computeIfAbsent(key(userId, conversationId),
                ignored -> new ArrayDeque<>());
        synchronized (history) {
            return new ArrayList<>(history);
        }
    }

    public void add(String userId, String conversationId, Message message) {
        Deque<Message> history = histories.computeIfAbsent(key(userId, conversationId),
                ignored -> new ArrayDeque<>());
        synchronized (history) {
            history.addLast(message);
            while (history.size() > MAX_MESSAGES) history.removeFirst();
        }
    }

    private String key(String userId, String conversationId) {
        return userId + "\u0000" + conversationId;
    }
}
