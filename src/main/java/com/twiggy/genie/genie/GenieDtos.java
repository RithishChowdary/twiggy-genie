package com.twiggy.genie.genie;

import java.util.List;

public class GenieDtos {
    public record ChatRequest(String conversationId, String message) {}
    public record ToolCall(String name, String outcome) {}
    public record ChatResponse(String conversationId, String reply, List<ToolCall> toolCalls) {}
}
