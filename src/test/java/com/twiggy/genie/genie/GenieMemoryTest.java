package com.twiggy.genie.genie;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GenieMemoryTest {
    @Test
    void memoryIsScopedByUserAndConversation() {
        GenieMemory memory = new GenieMemory();
        memory.add("user-a", "conversation-1", new UserMessage("hello"));
        memory.add("user-b", "conversation-1", new AssistantMessage("other"));

        assertEquals(1, memory.messages("user-a", "conversation-1").size());
        assertEquals(0, memory.messages("user-a", "conversation-2").size());
        assertEquals(1, memory.messages("user-b", "conversation-1").size());
    }
}
